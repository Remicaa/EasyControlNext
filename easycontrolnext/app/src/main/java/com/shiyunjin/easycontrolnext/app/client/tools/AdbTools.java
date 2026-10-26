package com.shiyunjin.easycontrolnext.app.client.tools;

import android.hardware.usb.UsbDevice;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
import java.util.regex.Pattern;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;

import com.shiyunjin.easycontrolnext.app.BuildConfig;
import com.shiyunjin.easycontrolnext.app.R;
import com.shiyunjin.easycontrolnext.app.adb.Adb;
import com.shiyunjin.easycontrolnext.app.adb.AdbConnectionManager;
import com.shiyunjin.easycontrolnext.app.entity.AppData;
import com.shiyunjin.easycontrolnext.app.entity.AppDetail;
import com.shiyunjin.easycontrolnext.app.entity.Device;
import com.shiyunjin.easycontrolnext.app.entity.MyInterface;
import com.shiyunjin.easycontrolnext.app.helper.PublicTools;

import io.github.muntashirakon.adb.AbsAdbConnectionManager;

public class AdbTools {
  private static final ConcurrentHashMap<String, Adb> allAdbConnect = new ConcurrentHashMap<>();
  public static final ArrayList<Device> devicesList = new ArrayList<>();
  public static final HashMap<String, UsbDevice> usbDevicesList = new HashMap<>();

  public interface PackagesCallback {
    void onResult(ArrayList<String> packages, boolean success);
  }

  public interface AppDetailsCallback {
    void onResult(ArrayList<AppDetail> apps, boolean success);
  }

  // 获取已安装应用列表（含应用名与图标）
  public static void getInstalledApps(Device device, boolean includeSystem, AppDetailsCallback callback) {
    new Thread(() -> {
      ArrayList<AppDetail> apps = new ArrayList<>();
      boolean success = false;
      try {
        Adb adb = connectADB(device);

        // 确保服务端 jar 存在于设备上
        String serverName = "/data/local/tmp/easycontrolnext_server_" + BuildConfig.VERSION_CODE + ".jar";
        String checkCmd = "[ -f " + serverName + " ] && echo EXISTS || echo MISSING";
        String checkOutput = adb.runAdbCmd(checkCmd);
        if (checkOutput == null || !checkOutput.contains("EXISTS")) {
          try (InputStream is = AppData.applicationContext.getResources().openRawResource(R.raw.easycontrolnext_server)) {
            adb.pushFile(is, serverName, null);
          } catch (Exception ignored) {
          }
        }

        // 调用服务端 listApps
        String cmd = "app_process -Djava.class.path=" + serverName + " / com.shiyunjin.easycontrolnext.server.Server listApps " + includeSystem;
        String output = adb.runAdbCmd(cmd);
        if (output != null && output.contains("[") && output.contains("]")) {
          int start = output.indexOf("[");
          int end = output.lastIndexOf("]");
          String jsonStr = output.substring(start, end + 1);
          JSONArray array = new JSONArray(jsonStr);
          for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String pkg = obj.optString("package", "").trim();
            String name = obj.optString("name", pkg).trim();
            String iconBase64 = obj.optString("icon", "").trim();
            Bitmap icon = null;
            if (!iconBase64.isEmpty()) {
              try {
                byte[] bytes = Base64.decode(iconBase64, Base64.NO_WRAP);
                icon = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
              } catch (Throwable ignored) {
              }
            }
            if (!pkg.isEmpty()) {
              apps.add(new AppDetail(pkg, name, icon));
            }
          }
        }

        // 兜底方案：如果服务端调用失败，回退到 pm list packages
        if (apps.isEmpty()) {
          String pmCmd = includeSystem ? "pm list packages" : "pm list packages -3";
          String pmOutput = adb.runAdbCmd(pmCmd);
          if (!includeSystem && (pmOutput == null || pmOutput.trim().isEmpty() || !pmOutput.contains("package:"))) {
            pmOutput = adb.runAdbCmd("pm list packages");
          }
          if (pmOutput != null && pmOutput.contains("package:")) {
            String[] lines = pmOutput.split("\r?\n");
            for (String line : lines) {
              String trimmed = line.trim();
              if (trimmed.startsWith("package:")) {
                String pkg = trimmed.substring("package:".length()).trim();
                if (!pkg.isEmpty()) {
                  apps.add(new AppDetail(pkg, pkg, null));
                }
              }
            }
          }
        }

        if (!apps.isEmpty()) {
          Collections.sort(apps, (a, b) -> a.name.compareToIgnoreCase(b.name));
          success = true;
        }
      } catch (Throwable ignored) {
      }
      callback.onResult(apps, success);
    }).start();
  }

  // 获取已安装应用包名列表
  public static void getInstalledPackages(Device device, boolean includeSystem, PackagesCallback callback) {
    getInstalledApps(device, includeSystem, (apps, success) -> {
      ArrayList<String> pkgs = new ArrayList<>();
      for (AppDetail app : apps) {
        pkgs.add(app.packageName);
      }
      callback.onResult(pkgs, success);
    });
  }

  // 连接ADB
  public static Adb connectADB(Device device) throws Exception {
    String addressId = device.isLinkDevice() ? device.address : device.address + ":" + device.adbPort;
    Adb adb = allAdbConnect.get(addressId);
    if (adb == null || adb.isClosed()) {
      if (device.isLinkDevice())
        adb = new Adb(usbDevicesList.get(addressId), AppData.keyPair);
      else {
        AbsAdbConnectionManager manager = AdbConnectionManager.keyPairClient(AppData.keyPair);
        if (device.pairPort != 0 && device.pairKey != "") {
          if (manager.pair(PublicTools.getIp(device.address), device.pairPort, device.pairKey)) {
            device.pairPort = 0;
            device.pairKey = "";
            AppData.dbHelper.update(device);
          }
        }

        manager.connect(PublicTools.getIp(device.address), device.adbPort);
        adb = new Adb(manager);
      }
      allAdbConnect.put(addressId, adb);
    }
    return adb;
  }

  public static void runOnceCmd(Device device, String cmd, MyInterface.MyFunctionBoolean handle) {
    new Thread(() -> {
      try {
        Adb adb = connectADB(device);
        adb.runAdbCmd(cmd);
        handle.run(true);
      } catch (Exception ignored) {
        handle.run(false);
      }
    }).start();
  }

  public static void restartOnTcpip(Device device, MyInterface.MyFunctionBoolean handle) {
    new Thread(() -> {
      try {
        Adb adb = connectADB(device);
        String output = adb.restartOnTcpip(5555);
        handle.run(output.contains("restarting"));
      } catch (Exception ignored) {
        handle.run(false);
      }
    }).start();
  }

  public static void pushFile(Device device, InputStream file, String fileName, MyInterface.MyFunctionInt handleProcess) {
    new Thread(() -> {
      try {
        String tempFileName = fileName;
        Adb adb = connectADB(device);
        // 因为糟糕的ADB，如果使用中文名的话，会崩溃，所以此处使用随机名词
        if (!Pattern.compile("^[a-zA-Z0-9\\(\\)\\-\\_\\[\\]\\.]+$").matcher(tempFileName).matches()) {
          int dotIndex = tempFileName.lastIndexOf(".");
          tempFileName = UUID.randomUUID() + (dotIndex == -1 ? "" : tempFileName.substring(dotIndex));
        }
        adb.pushFile(file, "/sdcard/Download/Easycontrol/" + tempFileName, handleProcess);
      } catch (Exception ignored) {
        handleProcess.run(-1);
      }
    }).start();
  }
}

package com.shiyunjin.easycontrolnext.app.helper;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.UUID;

import com.shiyunjin.easycontrolnext.app.R;
import com.shiyunjin.easycontrolnext.app.databinding.ItemExportConfigBinding;
import com.shiyunjin.easycontrolnext.app.databinding.ItemImportConfigBinding;
import com.shiyunjin.easycontrolnext.app.entity.AppData;
import com.shiyunjin.easycontrolnext.app.entity.Device;

public class DeviceConfigHelper {

  public interface OnDeviceImportedListener {
    void onImported(Device device);
  }

  // 复制配置参数
  public static void copySettings(Device from, Device to) {
    copySettings(from, to, false);
  }

  public static void copySettings(Device from, Device to, boolean overwriteIdentity) {
    if (from == null || to == null) return;
    if (overwriteIdentity || to.name == null || to.name.isEmpty()) {
      to.name = from.name;
    }
    if (overwriteIdentity || to.address == null || to.address.isEmpty()) {
      to.address = from.address;
    }
    to.startApp = from.startApp;
    to.adbPort = from.adbPort;
    to.serverPort = from.serverPort;
    to.listenClip = from.listenClip;
    to.isAudio = from.isAudio;
    to.maxSize = from.maxSize;
    to.maxFps = from.maxFps;
    to.maxVideoBit = from.maxVideoBit;
    to.useH265 = from.useH265;
    to.connectOnStart = from.connectOnStart;
    to.customResolutionOnConnect = from.customResolutionOnConnect;
    to.wakeOnConnect = from.wakeOnConnect;
    to.lightOffOnConnect = from.lightOffOnConnect;
    to.showNavBarOnConnect = from.showNavBarOnConnect;
    to.changeToFullOnConnect = from.changeToFullOnConnect;
    to.keepWakeOnRunning = from.keepWakeOnRunning;
    to.changeResolutionOnRunning = from.changeResolutionOnRunning;
    to.smallToMiniOnRunning = from.smallToMiniOnRunning;
    to.fullToMiniOnRunning = from.fullToMiniOnRunning;
    to.miniTimeoutOnRunning = from.miniTimeoutOnRunning;
    to.lockOnClose = from.lockOnClose;
    to.lightOnClose = from.lightOnClose;
    to.reconnectOnClose = from.reconnectOnClose;
    to.customResolutionWidth = from.customResolutionWidth;
    to.customResolutionHeight = from.customResolutionHeight;
    to.smallX = from.smallX;
    to.smallY = from.smallY;
    to.smallLength = from.smallLength;
    to.smallXLan = from.smallXLan;
    to.smallYLan = from.smallYLan;
    to.smallLengthLan = from.smallLengthLan;
    to.miniY = from.miniY;
  }

  // 转换为单个设备的 JSONObject
  public static JSONObject deviceToJson(Device device) {
    JSONObject obj = new JSONObject();
    try {
      obj.put("uuid", device.uuid);
      obj.put("name", device.name);
      obj.put("type", device.type);
      obj.put("address", device.address);
      obj.put("startApp", device.startApp);
      obj.put("adbPort", device.adbPort);
      obj.put("serverPort", device.serverPort);
      obj.put("listenClip", device.listenClip);
      obj.put("isAudio", device.isAudio);
      obj.put("maxSize", device.maxSize);
      obj.put("maxFps", device.maxFps);
      obj.put("maxVideoBit", device.maxVideoBit);
      obj.put("useH265", device.useH265);
      obj.put("connectOnStart", device.connectOnStart);
      obj.put("customResolutionOnConnect", device.customResolutionOnConnect);
      obj.put("wakeOnConnect", device.wakeOnConnect);
      obj.put("lightOffOnConnect", device.lightOffOnConnect);
      obj.put("showNavBarOnConnect", device.showNavBarOnConnect);
      obj.put("changeToFullOnConnect", device.changeToFullOnConnect);
      obj.put("keepWakeOnRunning", device.keepWakeOnRunning);
      obj.put("changeResolutionOnRunning", device.changeResolutionOnRunning);
      obj.put("smallToMiniOnRunning", device.smallToMiniOnRunning);
      obj.put("fullToMiniOnRunning", device.fullToMiniOnRunning);
      obj.put("miniTimeoutOnRunning", device.miniTimeoutOnRunning);
      obj.put("lockOnClose", device.lockOnClose);
      obj.put("lightOnClose", device.lightOnClose);
      obj.put("reconnectOnClose", device.reconnectOnClose);
      obj.put("customResolutionWidth", device.customResolutionWidth);
      obj.put("customResolutionHeight", device.customResolutionHeight);
      obj.put("smallX", device.smallX);
      obj.put("smallY", device.smallY);
      obj.put("smallLength", device.smallLength);
      obj.put("smallXLan", device.smallXLan);
      obj.put("smallYLan", device.smallYLan);
      obj.put("smallLengthLan", device.smallLengthLan);
      obj.put("miniY", device.miniY);
    } catch (JSONException ignored) {
    }
    return obj;
  }

  // 转换为多个设备的 JSONArray
  public static JSONArray devicesToJson(ArrayList<Device> devices) {
    JSONArray arr = new JSONArray();
    for (Device d : devices) {
      if (!d.isTempDevice()) {
        arr.put(deviceToJson(d));
      }
    }
    return arr;
  }

  // 从 JSONObject 构建 Device 对象
  public static Device jsonToDevice(JSONObject obj, String uuid) {
    if (uuid == null || uuid.isEmpty()) {
      uuid = obj.optString("uuid", "").trim();
    }
    if (uuid.isEmpty()) {
      uuid = UUID.randomUUID().toString();
    }
    int type = obj.optInt("type", Device.TYPE_NETWORK);
    Device device = new Device(uuid, type);
    device.name = obj.optString("name", "Device");
    device.address = obj.optString("address", "");
    device.startApp = obj.optString("startApp", "");
    int adbPort = obj.optInt("adbPort", 5555);
    device.adbPort = (adbPort >= 1 && adbPort <= 65535) ? adbPort : 5555;
    int serverPort = obj.optInt("serverPort", 25166);
    device.serverPort = (serverPort >= 1 && serverPort <= 65535) ? serverPort : 25166;
    device.listenClip = obj.optBoolean("listenClip", true);
    device.isAudio = obj.optBoolean("isAudio", false);
    int maxSize = obj.optInt("maxSize", 1600);
    device.maxSize = (maxSize >= 300) ? maxSize : 1600;
    int maxFps = obj.optInt("maxFps", 60);
    device.maxFps = (maxFps >= 10 && maxFps <= 144) ? maxFps : 60;
    int maxVideoBit = obj.optInt("maxVideoBit", 4);
    device.maxVideoBit = (maxVideoBit >= 1 && maxVideoBit <= 100) ? maxVideoBit : 4;
    device.useH265 = obj.optBoolean("useH265", true);
    device.connectOnStart = obj.optBoolean("connectOnStart", false);
    device.customResolutionOnConnect = obj.optBoolean("customResolutionOnConnect", false);
    device.wakeOnConnect = obj.optBoolean("wakeOnConnect", true);
    device.lightOffOnConnect = obj.optBoolean("lightOffOnConnect", false);
    device.showNavBarOnConnect = obj.optBoolean("showNavBarOnConnect", true);
    device.changeToFullOnConnect = obj.optBoolean("changeToFullOnConnect", false);
    device.keepWakeOnRunning = obj.optBoolean("keepWakeOnRunning", true);
    device.changeResolutionOnRunning = obj.optBoolean("changeResolutionOnRunning", false);
    device.smallToMiniOnRunning = obj.optBoolean("smallToMiniOnRunning", false);
    device.fullToMiniOnRunning = obj.optBoolean("fullToMiniOnRunning", true);
    device.miniTimeoutOnRunning = obj.optBoolean("miniTimeoutOnRunning", false);
    device.lockOnClose = obj.optBoolean("lockOnClose", true);
    device.lightOnClose = obj.optBoolean("lightOnClose", false);
    device.reconnectOnClose = obj.optBoolean("reconnectOnClose", false);
    device.customResolutionWidth = obj.optInt("customResolutionWidth", 1080);
    device.customResolutionHeight = obj.optInt("customResolutionHeight", 2400);
    device.smallX = obj.optInt("smallX", 200);
    device.smallY = obj.optInt("smallY", 200);
    device.smallLength = obj.optInt("smallLength", 800);
    device.smallXLan = obj.optInt("smallXLan", 200);
    device.smallYLan = obj.optInt("smallYLan", 200);
    device.smallLengthLan = obj.optInt("smallLengthLan", 800);
    device.miniY = obj.optInt("miniY", 200);
    return device;
  }

  // 解析 JSON 文本为设备列表
  public static ArrayList<Device> parseDevices(String jsonText) throws JSONException {
    ArrayList<Device> list = new ArrayList<>();
    if (jsonText == null) return list;
    jsonText = jsonText.trim();
    if (jsonText.startsWith("[")) {
      JSONArray arr = new JSONArray(jsonText);
      for (int i = 0; i < arr.length(); i++) {
        list.add(jsonToDevice(arr.getJSONObject(i), null));
      }
    } else if (jsonText.startsWith("{")) {
      JSONObject obj = new JSONObject(jsonText);
      if (obj.has("devices") && obj.optJSONArray("devices") != null) {
        JSONArray arr = obj.getJSONArray("devices");
        for (int i = 0; i < arr.length(); i++) {
          list.add(jsonToDevice(arr.getJSONObject(i), null));
        }
      } else {
        list.add(jsonToDevice(obj, null));
      }
    } else {
      throw new JSONException("Not a valid JSON");
    }
    return list;
  }

  // 导出单个设备配置弹窗
  public static void exportDevice(Context context, Device device) {
    try {
      JSONObject obj = deviceToJson(device);
      String jsonStr = obj.toString(2);
      showExportDialog(context, context.getString(R.string.config_export_title) + " - " + device.name, jsonStr);
    } catch (Exception e) {
      Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
    }
  }

  // 导出所有设备配置弹窗
  public static void exportAllDevices(Context context) {
    ArrayList<Device> devices = AppData.dbHelper.getAll();
    if (devices.isEmpty()) {
      Toast.makeText(context, context.getString(R.string.config_no_devices), Toast.LENGTH_SHORT).show();
      return;
    }
    try {
      JSONArray arr = devicesToJson(devices);
      String jsonStr = arr.toString(2);
      showExportDialog(context, context.getString(R.string.config_export_all_title), jsonStr);
    } catch (Exception e) {
      Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
    }
  }

  // 导出预览弹窗
  private static void showExportDialog(Context context, String title, String jsonStr) {
    ItemExportConfigBinding binding = ItemExportConfigBinding.inflate(LayoutInflater.from(context));
    Dialog dialog = ViewTools.createDialog(context, true, binding.getRoot());

    binding.exportTitle.setText(title);
    binding.exportContent.setText(jsonStr);

    binding.buttonCopy.setOnClickListener(v -> {
      copyToClipboard(context, jsonStr);
      Toast.makeText(context, context.getString(R.string.toast_copy), Toast.LENGTH_SHORT).show();
      dialog.dismiss();
    });

    binding.buttonShare.setOnClickListener(v -> {
      copyToClipboard(context, jsonStr);
      shareText(context, title, jsonStr);
      dialog.dismiss();
    });

    dialog.show();
  }

  // 导入配置弹窗
  public static void showImportDialog(Context context, OnDeviceImportedListener listener) {
    ItemImportConfigBinding binding = ItemImportConfigBinding.inflate(LayoutInflater.from(context));
    Dialog dialog = ViewTools.createDialog(context, true, binding.getRoot());

    binding.buttonPaste.setOnClickListener(v -> {
      String clipText = getFromClipboard(context);
      if (clipText != null && !clipText.isEmpty()) {
        binding.importContent.setText(clipText);
      } else {
        Toast.makeText(context, context.getString(R.string.config_import_failed), Toast.LENGTH_SHORT).show();
      }
    });

    binding.buttonConfirm.setOnClickListener(v -> {
      String content = binding.importContent.getText().toString().trim();
      if (content.isEmpty()) {
        Toast.makeText(context, context.getString(R.string.config_import_failed), Toast.LENGTH_SHORT).show();
        return;
      }
      try {
        ArrayList<Device> importedDevices = parseDevices(content);
        if (importedDevices.isEmpty()) {
          Toast.makeText(context, context.getString(R.string.config_import_failed), Toast.LENGTH_SHORT).show();
          return;
        }

        if (listener != null) {
          listener.onImported(importedDevices.get(0));
          Toast.makeText(context, context.getString(R.string.config_import_success), Toast.LENGTH_SHORT).show();
          dialog.dismiss();
        } else {
          for (Device d : importedDevices) {
            if (AppData.dbHelper.getByUUID(d.uuid) != null) {
              AppData.dbHelper.update(d);
            } else {
              AppData.dbHelper.insert(d);
            }
          }
          Intent updateIntent = new Intent();
          updateIntent.setAction(MyBroadcastReceiver.ACTION_UPDATE_DEVICE_LIST);
          context.sendBroadcast(updateIntent);
          if (AppData.mainActivity != null && AppData.mainActivity.deviceListAdapter != null) {
            AppData.mainActivity.deviceListAdapter.update();
          }
          Toast.makeText(context, context.getString(R.string.config_import_success) + " (" + importedDevices.size() + ")", Toast.LENGTH_SHORT).show();
          dialog.dismiss();
        }
      } catch (Exception e) {
        Toast.makeText(context, context.getString(R.string.config_import_failed), Toast.LENGTH_SHORT).show();
      }
    });

    dialog.show();
  }

  private static void copyToClipboard(Context context, String text) {
    ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
    if (clipboard != null) {
      clipboard.setPrimaryClip(ClipData.newPlainText("EasyControlNextConfig", text));
    }
  }

  private static String getFromClipboard(Context context) {
    ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
    if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null) {
      if (clipboard.getPrimaryClip().getItemCount() > 0) {
        CharSequence text = clipboard.getPrimaryClip().getItemAt(0).getText();
        if (text != null) return text.toString();
      }
    }
    return null;
  }

  private static void shareText(Context context, String title, String text) {
    Intent intent = new Intent(Intent.ACTION_SEND);
    intent.setType("text/plain");
    intent.putExtra(Intent.EXTRA_SUBJECT, title);
    intent.putExtra(Intent.EXTRA_TEXT, text);
    context.startActivity(Intent.createChooser(intent, title));
  }
}

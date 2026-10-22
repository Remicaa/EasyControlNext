package com.shiyunjin.easycontrolnext.app.helper;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Toast;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.shiyunjin.easycontrolnext.app.DeviceDetailActivity;
import com.shiyunjin.easycontrolnext.app.R;
import com.shiyunjin.easycontrolnext.app.client.Client;
import com.shiyunjin.easycontrolnext.app.client.tools.AdbTools;
import com.shiyunjin.easycontrolnext.app.databinding.ItemDevicesItemBinding;
import com.shiyunjin.easycontrolnext.app.databinding.ItemLaunchDeviceBinding;
import com.shiyunjin.easycontrolnext.app.databinding.ItemLoadingBinding;
import com.shiyunjin.easycontrolnext.app.databinding.ItemSetDeviceBinding;
import com.shiyunjin.easycontrolnext.app.entity.AppData;
import com.shiyunjin.easycontrolnext.app.entity.AppDetail;
import com.shiyunjin.easycontrolnext.app.entity.Device;

public class DeviceListAdapter extends BaseAdapter {

  private final Context context;
  private Device sendFileDevice;
  private static final int[] colors = {R.color.color1, R.color.color2, R.color.color3, R.color.color4, R.color.color5, R.color.color6, R.color.color7, R.color.color8, R.color.color9};
  private static final int[] onColors = {R.color.onColor1, R.color.onColor2, R.color.onColor3, R.color.onColor4, R.color.onColor5, R.color.onColor6, R.color.onColor7, R.color.onColor8, R.color.onColor9};

  // 生成随机数
  private final Random random = new Random();

  public DeviceListAdapter(Context c) {
    queryDevices();
    context = c;
  }

  @Override
  public int getCount() {
    return AdbTools.devicesList.size();
  }

  @Override
  public Object getItem(int i) {
    return null;
  }

  @Override
  public long getItemId(int i) {
    return 0;
  }

  @Override
  public View getView(int i, View view, ViewGroup viewGroup) {
    if (view == null) {
      ItemDevicesItemBinding devicesItemBinding = ItemDevicesItemBinding.inflate(LayoutInflater.from(context));
      view = devicesItemBinding.getRoot();
      view.setTag(devicesItemBinding);
    }
    // 获取设备
    Device device = AdbTools.devicesList.get(i);
    ItemDevicesItemBinding devicesItemBinding = (ItemDevicesItemBinding) view.getTag();
    // 设置卡片值
    int colorInt = random.nextInt(8);
    devicesItemBinding.deviceIconBackground.setBackgroundTintList(ColorStateList.valueOf(context.getResources().getColor(colors[colorInt])));
    devicesItemBinding.deviceIcon.setImageTintList(ColorStateList.valueOf(context.getResources().getColor(onColors[colorInt])));
    devicesItemBinding.deviceIcon.setImageResource(device.isNetworkDevice() ? R.drawable.wifi : R.drawable.link);
    devicesItemBinding.deviceType.setText(context.getString(device.isNetworkDevice() ? R.string.main_device_type_network : R.string.main_device_type_link));
    devicesItemBinding.deviceName.setText(device.name);
    // 单击事件
    devicesItemBinding.getRoot().setOnClickListener(v -> onClickDeviceCard(device));
    // 长按事件
    devicesItemBinding.getRoot().setOnLongClickListener(v -> {
      onLongClickCard(device);
      return true;
    });
    return view;
  }

  private int packageRequestId = 0;

  // 卡片单击事件 - 弹出启动模式选择弹窗
  private void onClickDeviceCard(Device device) {
    ItemLaunchDeviceBinding binding = ItemLaunchDeviceBinding.inflate(LayoutInflater.from(context));
    Dialog dialog = ViewTools.createDialog(context, true, binding.getRoot());

    binding.launchTitle.setText(device.name);

    // 模式1：正常启动（全屏镜像）
    binding.buttonStartNormal.setOnClickListener(v -> {
      dialog.cancel();
      Device runDevice = device.clone(device.uuid);
      runDevice.startApp = "";
      Client.startDevice(runDevice);
    });

    // 模式2：启动独立应用（虚拟显示屏）
    final int[] reqId = {++packageRequestId};

    Runnable loadPackages = () -> {
      int myReq = ++reqId[0];
      binding.appSpinner.setEnabled(false);
      binding.buttonLaunchApp.setEnabled(false);
      binding.buttonLaunchApp.setAlpha(0.5f);

      ArrayList<AppDetail> loadingList = new ArrayList<>();
      loadingList.add(new AppDetail("", context.getString(R.string.launch_device_app_loading), null));
      binding.appSpinner.setAdapter(new AppSpinnerAdapter(context, loadingList));

      boolean includeSystem = binding.checkAllApps.isChecked();
      AdbTools.getInstalledApps(device, includeSystem, (apps, success) -> {
        ((Activity) context).runOnUiThread(() -> {
          if (!dialog.isShowing() || myReq != reqId[0]) return;
          if (success && !apps.isEmpty()) {
            String savedApp = device.startApp != null ? device.startApp.trim() : "";
            if (savedApp.startsWith("+")) savedApp = savedApp.substring(1).trim();
            int selectedIndex = -1;
            if (!savedApp.isEmpty()) {
              for (int i = 0; i < apps.size(); i++) {
                if (apps.get(i).packageName.equalsIgnoreCase(savedApp)) {
                  selectedIndex = i;
                  break;
                }
              }
              if (selectedIndex == -1) {
                apps.add(0, new AppDetail(savedApp, savedApp, null));
                selectedIndex = 0;
              }
            }

            AppSpinnerAdapter adapter = new AppSpinnerAdapter(context, apps);
            binding.appSpinner.setAdapter(adapter);
            binding.appSpinner.setEnabled(true);
            binding.buttonLaunchApp.setEnabled(true);
            binding.buttonLaunchApp.setAlpha(1.0f);

            if (selectedIndex >= 0) {
              binding.appSpinner.setSelection(selectedIndex);
            }
          } else {
            ArrayList<AppDetail> emptyList = new ArrayList<>();
            emptyList.add(new AppDetail("", context.getString(R.string.launch_device_app_none), null));
            binding.appSpinner.setAdapter(new AppSpinnerAdapter(context, emptyList));
            binding.appSpinner.setEnabled(false);
            binding.buttonLaunchApp.setEnabled(false);
            binding.buttonLaunchApp.setAlpha(0.5f);
          }
        });
      });
    };

    binding.checkAllApps.setOnCheckedChangeListener((buttonView, isChecked) -> loadPackages.run());

    binding.buttonLaunchApp.setOnClickListener(v -> {
      Object selected = binding.appSpinner.getSelectedItem();
      if (selected instanceof AppDetail) {
        AppDetail detail = (AppDetail) selected;
        String selectedPkg = detail.packageName.trim();
        if (!selectedPkg.isEmpty()) {
          dialog.cancel();
          device.startApp = selectedPkg;
          if (!device.isTempDevice()) {
            AppData.dbHelper.update(device);
          }
          Client.startDevice(device);
          return;
        }
      }
      PublicTools.logToast("launch", context.getString(R.string.launch_device_app_none), true);
    });

    dialog.show();
    loadPackages.run();
  }

  private static class AppSpinnerAdapter extends BaseAdapter {
    private final Context context;
    private final List<AppDetail> items;
    private final LayoutInflater inflater;

    AppSpinnerAdapter(Context context, List<AppDetail> items) {
      this.context = context;
      this.items = items;
      this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
      return items.size();
    }

    @Override
    public AppDetail getItem(int position) {
      return items.get(position);
    }

    @Override
    public long getItemId(int position) {
      return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
      return createView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
      return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
      if (convertView == null) {
        convertView = inflater.inflate(R.layout.item_app_spinner_item, parent, false);
      }
      ImageView iconView = convertView.findViewById(R.id.app_icon);
      TextView nameView = convertView.findViewById(R.id.app_name);

      AppDetail item = getItem(position);
      if (item.icon != null) {
        iconView.setImageBitmap(item.icon);
        iconView.setVisibility(View.VISIBLE);
      } else if (!item.packageName.isEmpty()) {
        iconView.setImageResource(R.mipmap.ic_launcher);
        iconView.setVisibility(View.VISIBLE);
      } else {
        iconView.setVisibility(View.GONE);
      }

      if (item.packageName.isEmpty() || item.name.equalsIgnoreCase(item.packageName)) {
        nameView.setText(item.name);
      } else {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(item.name);
        int start = sb.length();
        sb.append(" (").append(item.packageName).append(")");
        sb.setSpan(new ForegroundColorSpan(context.getResources().getColor(R.color.onCardBackgroundSecond)), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new RelativeSizeSpan(0.85f), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        nameView.setText(sb);
      }
      return convertView;
    }
  }

  // 卡片长按事件
  private void onLongClickCard(Device device) {
    ItemSetDeviceBinding itemSetDeviceBinding = ItemSetDeviceBinding.inflate(LayoutInflater.from(context));
    Dialog dialog = ViewTools.createDialog(context, true, itemSetDeviceBinding.getRoot());
    // 有线设备
    itemSetDeviceBinding.buttonStartWireless.setVisibility(device.isLinkDevice() ? View.VISIBLE : View.GONE);
    // 设置监听
    itemSetDeviceBinding.buttonStartWireless.setOnClickListener(v -> {
      dialog.cancel();
      restartWireless(device);
    });
    itemSetDeviceBinding.buttonRecover.setOnClickListener(v -> {
      dialog.cancel();
      reset(device);
    });
    itemSetDeviceBinding.buttonChange.setOnClickListener(v -> {
      dialog.cancel();
      Intent intent = new Intent(context, DeviceDetailActivity.class);
      intent.putExtra("uuid", device.uuid);
      context.startActivity(intent);
    });
    itemSetDeviceBinding.buttonDelete.setOnClickListener(v -> {
      AppData.dbHelper.delete(device);
      update();
      dialog.cancel();
    });
    itemSetDeviceBinding.buttonExport.setOnClickListener(v -> {
      dialog.cancel();
      DeviceConfigHelper.exportDevice(context, device);
    });
    dialog.show();
    itemSetDeviceBinding.buttonPushFile.setOnClickListener(v -> {
      dialog.cancel();
      sendFileDevice = device;
      Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
      intent.setType("*/*");
      intent.addCategory(Intent.CATEGORY_OPENABLE);
      intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
      ((Activity) context).startActivityForResult(intent, 1);
    });
  }

  private void queryDevices() {
    ArrayList<Device> rawDevices = AppData.dbHelper.getAll();
    ArrayList<Device> tmp1 = new ArrayList<>();
    ArrayList<Device> tmp2 = new ArrayList<>();
    for (Device device : rawDevices) {
      if (device.isLinkDevice() && AdbTools.usbDevicesList.containsKey(device.address)) tmp1.add(device);
      else if (device.isNetworkDevice()) tmp2.add(device);
    }
    AdbTools.devicesList.clear();
    AdbTools.devicesList.addAll(tmp1);
    AdbTools.devicesList.addAll(tmp2);
  }

  private void restartWireless(Device device) {
    Pair<ItemLoadingBinding, Dialog> loading = ViewTools.createLoading(context);
    loading.second.show();
    AdbTools.restartOnTcpip(device, result -> AppData.uiHandler.post(() -> {
      loading.second.cancel();
      Toast.makeText(context, context.getString(result ? R.string.toast_success : R.string.toast_fail), Toast.LENGTH_SHORT).show();
    }));
  }

  private void reset(Device device) {
    Pair<ItemLoadingBinding, Dialog> loading = ViewTools.createLoading(context);
    loading.second.show();
    AdbTools.runOnceCmd(device, "wm size reset", result -> AppData.uiHandler.post(() -> {
      loading.second.cancel();
      Toast.makeText(context, context.getString(result ? R.string.toast_success : R.string.toast_fail), Toast.LENGTH_SHORT).show();
    }));
  }

  public void pushFile(InputStream inputStream, String fileName) {
    if (inputStream == null) return;
    Pair<ItemLoadingBinding, Dialog> loading = ViewTools.createLoading(context);
    loading.second.show();
    AdbTools.pushFile(sendFileDevice, inputStream, fileName, process -> AppData.uiHandler.post(() -> {
      if (process < 0) {
        loading.second.cancel();
        Toast.makeText(context, context.getString(R.string.toast_fail), Toast.LENGTH_SHORT).show();
      } else if (process == 100) {
        loading.second.cancel();
        Toast.makeText(context, context.getString(R.string.toast_success), Toast.LENGTH_SHORT).show();
      } else loading.first.text.setText(process + " %");
    }));
  }

  public void update() {
    queryDevices();
    notifyDataSetChanged();
  }

}

/*
 * 本项目大量借鉴学习了开源投屏软件：Scrcpy，在此对该项目表示感谢
 */
package com.shiyunjin.easycontrolnext.server.helper;

import android.annotation.TargetApi;
import android.content.AttributionSource;
import android.content.Context;
import android.content.ContextWrapper;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Process;

import java.lang.reflect.Constructor;

public final class FakeContext extends ContextWrapper {

  public static final String PACKAGE_NAME = "com.android.shell";
  public static final int ROOT_UID = 0; // Like android.os.Process.ROOT_UID, but before API 29

  private static FakeContext INSTANCE;

  public static synchronized FakeContext get() {
    if (INSTANCE == null) {
      INSTANCE = new FakeContext();
    }
    return INSTANCE;
  }

  private FakeContext() {
    super(Workarounds.getSystemContext());
  }

  @Override
  public String getPackageName() {
    return PACKAGE_NAME;
  }

  @Override
  public String getOpPackageName() {
    return PACKAGE_NAME;
  }

  @TargetApi(Build.VERSION_CODES.S)
  @Override
  public AttributionSource getAttributionSource() {
    AttributionSource.Builder builder = new AttributionSource.Builder(Process.SHELL_UID);
    builder.setPackageName(PACKAGE_NAME);
    return builder.build();
  }

  public int getDeviceId() {
    return 0;
  }

  @Override
  public Context getApplicationContext() {
    return this;
  }

  @Override
  public Object getSystemService(String name) {
    if (Context.DISPLAY_SERVICE.equals(name)) {
      try {
        Constructor<DisplayManager> ctor = DisplayManager.class.getDeclaredConstructor(Context.class);
        ctor.setAccessible(true);
        return ctor.newInstance(this);
      } catch (Exception ignored) {
      }
    }
    return super.getSystemService(name);
  }
}

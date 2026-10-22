package com.shiyunjin.easycontrolnext.server.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Looper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@SuppressLint("PrivateApi")
public final class Workarounds {

  private static Class<?> ACTIVITY_THREAD_CLASS;
  private static Object ACTIVITY_THREAD;

  private Workarounds() {}

  public static void apply() {
    try {
      if (Looper.myLooper() == null) {
        Looper.prepareMainLooper();
      }
      if (ACTIVITY_THREAD == null) {
        ACTIVITY_THREAD_CLASS = Class.forName("android.app.ActivityThread");
        Constructor<?> activityThreadConstructor = ACTIVITY_THREAD_CLASS.getDeclaredConstructor();
        activityThreadConstructor.setAccessible(true);
        ACTIVITY_THREAD = activityThreadConstructor.newInstance();

        Field sCurrentActivityThreadField = ACTIVITY_THREAD_CLASS.getDeclaredField("sCurrentActivityThread");
        sCurrentActivityThreadField.setAccessible(true);
        sCurrentActivityThreadField.set(null, ACTIVITY_THREAD);

        Field mSystemThreadField = ACTIVITY_THREAD_CLASS.getDeclaredField("mSystemThread");
        mSystemThreadField.setAccessible(true);
        mSystemThreadField.setBoolean(ACTIVITY_THREAD, true);

        try {
          Method getSysCtx = ACTIVITY_THREAD_CLASS.getDeclaredMethod("getSystemContext");
          Context sysCtx = (Context) getSysCtx.invoke(ACTIVITY_THREAD);
          android.app.Application app = new android.app.Application();
          Method attachBaseContext = android.content.ContextWrapper.class.getDeclaredMethod("attachBaseContext", Context.class);
          attachBaseContext.setAccessible(true);
          attachBaseContext.invoke(app, sysCtx);

          Field mInitialApplicationField = ACTIVITY_THREAD_CLASS.getDeclaredField("mInitialApplication");
          mInitialApplicationField.setAccessible(true);
          mInitialApplicationField.set(ACTIVITY_THREAD, app);
        } catch (Throwable ignoredApp) {
        }
      }
    } catch (Throwable ignored) {
    }
  }

  public static Context getSystemContext() {
    try {
      apply();
      Method getSystemContextMethod = ACTIVITY_THREAD_CLASS.getDeclaredMethod("getSystemContext");
      return (Context) getSystemContextMethod.invoke(ACTIVITY_THREAD);
    } catch (Throwable ignored) {
      return null;
    }
  }
}

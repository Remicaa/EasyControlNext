package com.shiyunjin.easycontrolnext.app.entity;

import android.graphics.Bitmap;

public class AppDetail {
  public final String packageName;
  public final String name;
  public final Bitmap icon;

  public AppDetail(String packageName, String name, Bitmap icon) {
    this.packageName = packageName != null ? packageName : "";
    this.name = name != null && !name.isEmpty() ? name : this.packageName;
    this.icon = icon;
  }

  @Override
  public String toString() {
    if (name.equalsIgnoreCase(packageName) || packageName.isEmpty()) {
      return name;
    }
    return name + " (" + packageName + ")";
  }
}

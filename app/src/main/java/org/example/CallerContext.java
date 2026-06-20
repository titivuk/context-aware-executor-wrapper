package org.example;

public class CallerContext {
  public final static ScopedValue<CallerContext> ctx = ScopedValue.newInstance();

  private final String name;

  public CallerContext(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }
}

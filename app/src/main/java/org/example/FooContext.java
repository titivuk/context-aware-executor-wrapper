package org.example;

public class FooContext {
  public final static ScopedValue<FooContext> ctx = ScopedValue.newInstance();

  private final String foo;

  public FooContext(String foo) {
    this.foo = foo;
  }

  public String getFoo() {
    return foo;
  }
}

package org.example;

import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

public class ContextAwareExecutor implements ExecutorService {

  private final ExecutorService delegate;
  private final List<ScopedValue<?>> scopedValues;

  private ContextAwareExecutor(ExecutorService delegate, ScopedValue<?>[] scopedValues) {
    this.delegate = delegate;
    this.scopedValues = List.of(scopedValues);
  }

  public static ExecutorService withContext(ExecutorService delegate, ScopedValue<?>... scopedValues) {
    return new ContextAwareExecutor(delegate, scopedValues);
  }

  @Override
  public void shutdown() {
    delegate.shutdown();
  }

  @Override
  public List<Runnable> shutdownNow() {
    return delegate.shutdownNow();
  }

  @Override
  public boolean isShutdown() {
    return delegate.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return delegate.isTerminated();
  }

  @Override
  public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
    return delegate.awaitTermination(timeout, unit);
  }

  @Override
  public <T> Future<T> submit(Callable<T> task) {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.submit(task);
    }

    return delegate.submit(() -> carrier.call(task::call));
  }

  @Override
  public <T> Future<T> submit(Runnable task, T result) {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.submit(task, result);
    }

    return delegate.submit(() -> carrier.run(task), result);
  }

  @Override
  public Future<?> submit(Runnable task) {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.submit(task);
    }

    return delegate.submit(() -> carrier.run(task));
  }

  @Override
  public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) throws InterruptedException {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.invokeAll(tasks);
    }

    Collection<? extends Callable<T>> ctxAwareTasks = tasks
        .stream()
        .map(
            t -> (Callable<T>) () -> carrier.call(t::call)
        ).toList();

    return delegate.invokeAll(ctxAwareTasks);
  }

  @Override
  public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.invokeAll(tasks, timeout, unit);
    }

    Collection<? extends Callable<T>> ctxAwareTasks = tasks
        .stream()
        .map(
            t -> (Callable<T>) () -> carrier.call(t::call)
        ).toList();

    return delegate.invokeAll(ctxAwareTasks, timeout, unit);
  }

  @Override
  public <T> T invokeAny(Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.invokeAny(tasks);
    }

    Collection<? extends Callable<T>> ctxAwareTasks = tasks
        .stream()
        .map(
            t -> (Callable<T>) () -> carrier.call(t::call)
        ).toList();

    return delegate.invokeAny(ctxAwareTasks);

  }

  @Override
  public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
    var carrier = getCarrier();
    if (carrier == null) {
      return delegate.invokeAny(tasks, timeout, unit);
    }

    Collection<? extends Callable<T>> ctxAwareTasks = tasks
        .stream()
        .map(
            t -> (Callable<T>) () -> carrier.call(t::call)
        ).toList();

    return delegate.invokeAny(ctxAwareTasks, timeout, unit);
  }

  @Override
  public void execute(Runnable command) {
    var carrier = getCarrier();
    if (carrier == null) {
      delegate.execute(command);
      return;
    }

    delegate.execute(() -> carrier.run(command));
  }

  private ScopedValue.@Nullable Carrier getCarrier() {
    if (scopedValues.isEmpty()) {
      return null;
    }

    var carrier = firstBind(scopedValues.getFirst());
    for (int i = 1; i < scopedValues.size(); i++) {
      carrier = bind(carrier, scopedValues.get(i));
    }

    return carrier;
  }

  private static <T> ScopedValue.Carrier firstBind(ScopedValue<T> key) {
    return ScopedValue.where(key, key.get());
  }

  private static <T> ScopedValue.Carrier bind(ScopedValue.Carrier carrier, ScopedValue<T> key) {
    return carrier.where(key, key.get());
  }
}

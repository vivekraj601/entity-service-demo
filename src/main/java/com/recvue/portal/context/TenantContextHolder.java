package com.recvue.portal.context;

/**
 * Thread-local holder for {@link TenantContext}. Must be cleared after each request to avoid
 * leaking context into pooled threads (e.g. in {@link TenantContextFilter} in a {@code finally}
 * block).
 */
public final class TenantContextHolder {

  private static final ThreadLocal<TenantContext> HOLDER = new ThreadLocal<>();

  private TenantContextHolder() {}

  public static TenantContext get() {
    TenantContext context = HOLDER.get();
    return context != null ? context : TenantContext.EMPTY;
  }

  public static void set(TenantContext context) {
    if (context != null) {
      HOLDER.set(context);
    } else {
      clear();
    }
  }

  public static void clear() {
    HOLDER.remove();
  }
}

package polar.ru.api.events;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class EventInvoker {
   private static final ConcurrentHashMap<Class<?>, Object> classRegistry = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<Class<? extends Event>, List<EventInvoker.Invocation>> invocationCache = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<Class<? extends Event>, List<EventInvoker.Invocation>> resolvedCache = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<String, Long> slowHandlerWarnings = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<String, Long> slowEventWarnings = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<String, Long> handlerCrashWarnings = new ConcurrentHashMap<>();
   private static final boolean PERF_DEBUG = Boolean.parseBoolean(System.getProperty("polar.perf.debug", "false"));
   private static final long SLOW_HANDLER_NANOS = Long.getLong("polar.perf.handlerMs", 8L) * 1000000L;
   private static final long SLOW_EVENT_NANOS = Long.getLong("polar.perf.eventMs", 18L) * 1000000L;
   private static final long WARN_COOLDOWN_NANOS = Long.getLong("polar.perf.cooldownMs", 1000L) * 1000000L;
   private static volatile boolean cacheDirty = true;

   public static void register(Object obj) {
      classRegistry.putIfAbsent(obj.getClass(), obj);
      cacheDirty = true;
   }

   public static void unregister(Object obj) {
      classRegistry.remove(obj.getClass());
      cacheDirty = true;
   }

   public static void clean() {
      classRegistry.clear();
      invocationCache.clear();
      resolvedCache.clear();
      cacheDirty = false;
   }

   public static void invoke(Event event) {
      long eventStart = PERF_DEBUG ? System.nanoTime() : 0L;
      if (cacheDirty) {
         rebuildCache();
      }

      List<EventInvoker.Invocation> invocations = resolveInvocations((Class<? extends Event>)event.getClass());
      if (invocations != null && !invocations.isEmpty()) {
         for (EventInvoker.Invocation invocation : invocations) {
            Method method = invocation.method();
            EventInvoker.Dispatcher dispatcher = invocation.dispatcher();
            long handlerStart = PERF_DEBUG ? System.nanoTime() : 0L;

            try {
               if (dispatcher != null) {
                  dispatcher.invoke(invocation.listener(), event);
               } else {
                  method.invoke(invocation.listener(), event);
               }
            } catch (Throwable var12) {
               logHandlerCrash(event, invocation, var12);
            } finally {
               if (PERF_DEBUG) {
                  long elapsed = System.nanoTime() - handlerStart;
                  if (elapsed >= SLOW_HANDLER_NANOS) {
                     logSlowHandler(event, invocation, elapsed);
                  }
               }
            }
         }

         if (PERF_DEBUG) {
            long elapsed = System.nanoTime() - eventStart;
            if (elapsed >= SLOW_EVENT_NANOS) {
               logSlowEvent(event, elapsed, invocations.size());
            }
         }
      }
   }

   public static boolean hasListeners(Class<? extends Event> eventClass) {
      if (cacheDirty) {
         rebuildCache();
      }

      List<EventInvoker.Invocation> invocations = resolveInvocations(eventClass);
      return invocations != null && !invocations.isEmpty();
   }

   private static List<EventInvoker.Invocation> resolveInvocations(Class<? extends Event> eventClass) {
      List<EventInvoker.Invocation> cached = resolvedCache.get(eventClass);
      return cached != null ? cached : resolvedCache.computeIfAbsent(eventClass, key -> {
         ArrayList<EventInvoker.Invocation> merged = new ArrayList<>();

         for (Entry<Class<? extends Event>, List<EventInvoker.Invocation>> entry : invocationCache.entrySet()) {
            if (entry.getKey().isAssignableFrom((Class<?>)key)) {
               merged.addAll(entry.getValue());
            }
         }

         if (merged.isEmpty()) {
            return List.of();
         }

         merged.sort((a, b) -> {
            int priorityCompare = Integer.compare(b.priority(), a.priority());
            if (priorityCompare != 0) {
               return priorityCompare;
            }

            int classCompare = a.listener().getClass().getName().compareTo(b.listener().getClass().getName());
            return classCompare != 0 ? classCompare : a.method().getName().compareTo(b.method().getName());
         });
         return merged;
      });
   }

   private static synchronized void rebuildCache() {
      if (cacheDirty) {
         ConcurrentHashMap<Class<? extends Event>, List<EventInvoker.Invocation>> rebuilt = new ConcurrentHashMap<>();

         for (Object listener : classRegistry.values()) {
            for (Method method : listener.getClass().getDeclaredMethods()) {
               if (method.isAnnotationPresent(EventLink.class)) {
                  Class<?>[] parameters = method.getParameterTypes();
                  if (parameters.length == 1 && Event.class.isAssignableFrom(parameters[0])) {
                     Class<? extends Event> eventClass = (Class<? extends Event>)parameters[0];
                     method.setAccessible(true);
                     EventInvoker.Dispatcher dispatcher = buildDispatcher(method, listener.getClass(), eventClass);
                     rebuilt.computeIfAbsent(eventClass, key -> new ArrayList<>())
                        .add(new EventInvoker.Invocation(listener, method, method.getAnnotation(EventLink.class).priority(), dispatcher));
                  }
               }
            }
         }

         for (List<EventInvoker.Invocation> invocations : rebuilt.values()) {
            invocations.sort((a, b) -> {
               int priorityCompare = Integer.compare(b.priority(), a.priority());
               if (priorityCompare != 0) {
                  return priorityCompare;
               }

               int classCompare = a.listener().getClass().getName().compareTo(b.listener().getClass().getName());
               return classCompare != 0 ? classCompare : a.method().getName().compareTo(b.method().getName());
            });
         }

         invocationCache.clear();
         invocationCache.putAll(rebuilt);
         resolvedCache.clear();
         cacheDirty = false;
      }
   }

   private static void logHandlerCrash(Event event, EventInvoker.Invocation invocation, Throwable throwable) {
      String key = "crash:" + event.getClass().getSimpleName() + ":" + invocation.listener().getClass().getName() + "#" + invocation.method().getName();
      if (canWarn(handlerCrashWarnings, key)) {
         System.out.println("[Lumenium] Handler error (suppressed): " + key.substring(6));
         throwable.printStackTrace();
      }
   }

   private static void logSlowHandler(Event event, EventInvoker.Invocation invocation, long elapsedNanos) {
      String listenerName = invocation.listener().getClass().getSimpleName();
      String methodName = invocation.method().getName();
      String eventName = event.getClass().getSimpleName();
      String key = "handler:" + eventName + ":" + listenerName + "#" + methodName;
      if (canWarn(slowHandlerWarnings, key)) {
         System.out
            .println(
               String.format(Locale.ROOT, "[PerfDebug] Slow handler: %s -> %s#%s took %.2f ms", eventName, listenerName, methodName, elapsedNanos / 1000000.0)
            );
      }
   }

   private static void logSlowEvent(Event event, long elapsedNanos, int invocationCount) {
      String eventName = event.getClass().getSimpleName();
      String key = "event:" + eventName;
      if (canWarn(slowEventWarnings, key)) {
         System.out
            .println(
               String.format(Locale.ROOT, "[PerfDebug] Slow event: %s took %.2f ms for %d handlers", eventName, elapsedNanos / 1000000.0, invocationCount)
            );
      }
   }

   private static boolean canWarn(ConcurrentHashMap<String, Long> warnings, String key) {
      long now = System.nanoTime();
      Long lastWarn = warnings.get(key);
      if (lastWarn != null && now - lastWarn < WARN_COOLDOWN_NANOS) {
         return false;
      }

      warnings.put(key, now);
      return true;
   }

   private static EventInvoker.Dispatcher buildDispatcher(Method method, Class<?> listenerClass, Class<? extends Event> eventClass) {
      try {
         Lookup lookup = MethodHandles.lookup();
         MethodHandle target = lookup.unreflect(method);
         MethodType interfaceType = MethodType.methodType(void.class, Object.class, Event.class);
         MethodHandle adapted = target.asType(interfaceType);
         CallSite site = LambdaMetafactory.metafactory(
            lookup,
            "invoke",
            MethodType.methodType(EventInvoker.Dispatcher.class),
            interfaceType,
            adapted,
            MethodType.methodType(void.class, listenerClass, eventClass)
         );
         return (EventInvoker.Dispatcher)site.getTarget().invoke();
      } catch (Throwable t) {
         return null;
      }
   }

   @FunctionalInterface
   private interface Dispatcher {
      void invoke(Object var1, Event var2) throws Throwable;
   }

   private record Invocation(Object listener, Method method, int priority, EventInvoker.Dispatcher dispatcher) {
   }
}

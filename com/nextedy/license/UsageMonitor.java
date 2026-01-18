/*     */ package com.nextedy.license;
/*     */ 
/*     */ import com.polarion.core.util.logging.Logger;
/*     */ import java.time.Duration;
/*     */ import java.time.Instant;
/*     */ import java.time.temporal.ChronoUnit;
/*     */ import java.util.concurrent.Executors;
/*     */ import java.util.concurrent.ScheduledExecutorService;
/*     */ import java.util.concurrent.ScheduledFuture;
/*     */ import java.util.concurrent.ThreadFactory;
/*     */ import java.util.concurrent.TimeUnit;
/*     */ import java.util.concurrent.atomic.AtomicReference;
/*     */ import java.util.function.Supplier;
/*     */ 
/*     */ public class UsageMonitor {
/*     */   private static final String THREAD_NAME = "license-usage-monitor";
/*     */   private static final String LOGGER_REF = "PolarionLicensing";
/*     */   
/*     */   public static class UsageData {
/*     */     private volatile int current;
/*     */     
/*     */     public UsageData() {
/*  23 */       reset();
/*     */     }
/*     */     private volatile int peak; private volatile int limit;
/*     */     public void reset() {
/*  27 */       this.current = 0;
/*  28 */       this.peak = 0;
/*  29 */       this.limit = 0;
/*     */     }
/*     */     
/*     */     public boolean isReportable() {
/*  33 */       return (this.peak > 0);
/*     */     }
/*     */     
/*     */     public void setCurrent(int current) {
/*  37 */       this.current = current;
/*     */     }
/*     */     
/*     */     public void setPeak(int peak) {
/*  41 */       this.peak = peak;
/*     */     }
/*     */     
/*     */     public void setLimit(int limit) {
/*  45 */       this.limit = limit;
/*     */     }
/*     */     
/*     */     public int getCurrent() {
/*  49 */       return this.current;
/*     */     }
/*     */     
/*     */     public int getPeak() {
/*  53 */       return this.peak;
/*     */     }
/*     */     
/*     */     public int getLimit() {
/*  57 */       return this.limit;
/*     */     }
/*     */ 
/*     */     
/*     */     public String toString() {
/*  62 */       return String.format("current:%d,peak:%d,limit:%d", new Object[] { Integer.valueOf(this.current), Integer.valueOf(this.peak), Integer.valueOf(this.limit) });
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*  68 */   private static final Logger log = LogFactory.getLogger("PolarionLicensing");
/*     */   
/*     */   private static UsageMonitor instance;
/*  71 */   private UsageData usage = new UsageData();
/*  72 */   private AtomicReference<ScheduledFuture<?>> handle = new AtomicReference<>();
/*  73 */   private AtomicReference<Boolean> warned = new AtomicReference<>(Boolean.valueOf(false));
/*  74 */   private AtomicReference<String> product = new AtomicReference<>();
/*  75 */   private AtomicReference<Supplier<Integer>> currentSupplier = new AtomicReference<>();
/*     */   private ScheduledExecutorService scheduler;
/*     */   private boolean running = false;
/*     */   
/*     */   public UsageMonitor() {
/*  80 */     this.scheduler = 
/*  81 */       Executors.newSingleThreadScheduledExecutor(
/*  82 */         new ThreadFactory() {
/*  83 */           private final ThreadFactory defaultFactory = Executors.defaultThreadFactory();
/*     */ 
/*     */           
/*     */           public Thread newThread(Runnable r) {
/*  87 */             Thread t = this.defaultFactory.newThread(r);
/*  88 */             t.setName("license-usage-monitor");
/*  89 */             t.setDaemon(true);
/*  90 */             return t;
/*     */           }
/*     */         });
/*     */   }
/*     */   
/*     */   public static UsageMonitor getInstance() {
/*  96 */     if (instance == null) {
/*  97 */       instance = new UsageMonitor();
/*     */     }
/*  99 */     return instance;
/*     */   }
/*     */   
/*     */   public boolean isRunning() {
/* 103 */     return this.running;
/*     */   }
/*     */   
/*     */   public void run(String product, Supplier<Integer> currentSupplier) {
/* 107 */     if (this.running) {
/*     */       return;
/*     */     }
/* 110 */     this.currentSupplier.set(currentSupplier);
/* 111 */     this.product.set(product);
/* 112 */     Instant now = Instant.now();
/* 113 */     ScheduledFuture<?> futureHandle = 
/* 114 */       this.scheduler.scheduleAtFixedRate(
/* 115 */         safe(this::report), 
/* 116 */         Duration.between(now, now.truncatedTo(ChronoUnit.HOURS).plus(1L, ChronoUnit.HOURS))
/* 117 */         .getSeconds(), 
/* 118 */         TimeUnit.HOURS.toSeconds(1L), 
/* 119 */         TimeUnit.SECONDS);
/* 120 */     this.handle.set(futureHandle);
/* 121 */     this.running = true;
/*     */   }
/*     */   
/*     */   public void update(int limit) {
/* 125 */     int current = ((Integer)((Supplier<Integer>)this.currentSupplier.get()).get()).intValue();
/* 126 */     this.usage.setCurrent(current);
/* 127 */     this.usage.setLimit(limit);
/* 128 */     if (this.usage.getPeak() < current) {
/* 129 */       this.usage.setPeak(current);
/*     */     }
/*     */     
/* 132 */     if (current > limit) {
/* 133 */       warn();
/*     */     }
/*     */   }
/*     */   
/*     */   private void report() {
/* 138 */     if (log == null || !this.usage.isReportable()) {
/*     */       return;
/*     */     }
/* 141 */     this.usage.setCurrent(((Integer)((Supplier<Integer>)this.currentSupplier.get()).get()).intValue());
/* 142 */     log.info(formatMessage(this.usage.toString()));
/* 143 */     this.warned.set(Boolean.valueOf(false));
/* 144 */     this.usage.reset();
/*     */   }
/*     */   
/*     */   private void warn() {
/* 148 */     if (log == null || ((Boolean)this.warned.get()).booleanValue()) {
/*     */       return;
/*     */     }
/* 151 */     log.warn(formatMessage("license violated"));
/* 152 */     this.warned.set(Boolean.valueOf(true));
/*     */   }
/*     */   
/*     */   private static String formatMessage(String message) {
/* 156 */     return String.format("%s STATS: %s", new Object[] { instance.product.get(), message });
/*     */   }
/*     */   
/*     */   private static Runnable safe(Runnable r) {
/* 160 */     return () -> {
/*     */         try {
/*     */           paramRunnable.run();
/* 163 */         } catch (Throwable t) {
/*     */           Logger log = LogFactory.getLogger("PolarionLicensing");
/*     */           if (log != null)
/*     */             log.error(t.getLocalizedMessage(), t); 
/*     */         } 
/*     */       };
/*     */   }
/*     */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\UsageMonitor.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
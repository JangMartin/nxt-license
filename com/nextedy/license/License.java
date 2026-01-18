/*     */ package com.nextedy.license;
/*     */ 
/*     */ import com.google.gson.Gson;
/*     */ import com.google.gson.GsonBuilder;
/*     */ import com.polarion.core.util.logging.Logger;
/*     */ import java.security.KeyFactory;
/*     */ import java.security.PrivateKey;
/*     */ import java.security.PublicKey;
/*     */ import java.security.Signature;
/*     */ import java.security.spec.X509EncodedKeySpec;
/*     */ import java.text.ParseException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Base64;
/*     */ import java.util.Collections;
/*     */ import java.util.Date;
/*     */ import java.util.HashSet;
/*     */ import java.util.Set;
/*     */ import java.util.function.Supplier;
/*     */ 
/*     */ 
/*     */ public class License
/*     */ {
/*  23 */   private static transient String PUBLIC_KEY = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBALody1+pvT7+WBPK8Hp6D6LN65X/6leOaMd4fYubj+lLmNC4e7RFn+Zl1jtiKD7bKNDG/h2rOTBO+Mpd2iUxkfMCAwEAAQ==";
/*  24 */   private static final Logger log = LogFactory.getLogger(License.class);
/*     */   
/*     */   public static final String NONE_TYPE = "None";
/*     */   
/*     */   public static final String EVAL_TYPE = "Eval";
/*     */   public static final String STANDARD_TYPE = "Standard";
/*     */   public static final String UNLIMITED_TYPE = "Unlimited";
/*     */   private static final String DATEFORMAT = "yyyy-MM-dd";
/*  32 */   private static Gson EXPORT = (new GsonBuilder()).setDateFormat("yyyy-MM-dd").setPrettyPrinting().create();
/*  33 */   private static Gson SIGN = (new GsonBuilder()).setDateFormat("yyyy-MM-dd").create();
/*     */   
/*     */   private String product;
/*     */   
/*     */   private transient int numUsers;
/*     */   
/*     */   public void setNumberOfUsersOnServer(int numUsers) {
/*  40 */     this.numUsers = numUsers;
/*     */   }
/*     */   
/*  43 */   private transient Set<String> configuredNamedUsers = null;
/*     */   
/*     */   public void setConfiguredNamedUsers(Set<String> configuredNamedUsers) {
/*  46 */     this.configuredNamedUsers = configuredNamedUsers;
/*     */   }
/*     */ 
/*     */   
/*  50 */   private transient Set<String> loggedInUsers = Collections.emptySet(); private transient Supplier<Set<String>> loggedInUsersSupplier; private String licenseType;
/*     */   private Date expires;
/*     */   private Date maintenanceExpires;
/*     */   private String licensee;
/*     */   private String email;
/*     */   private String server;
/*     */   private String baseUrl;
/*     */   private String namedUsers;
/*     */   private String concurrentUsers;
/*     */   private String serverUsers;
/*     */   private String signature;
/*     */   private transient Set<String> configuredConcurrentUsers;
/*     */   private transient boolean validated;
/*     */   private transient boolean valid;
/*     */   private transient String checkProduct;
/*     */   private transient Date releaseDate;
/*     */   
/*     */   public String getServerUsers() {
/*  68 */     return this.serverUsers;
/*     */   }
/*     */   
/*     */   public void setServerUsers(String serverUsers) {
/*  72 */     this.serverUsers = serverUsers;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public License(String product, int serverUsers, Set<String> configuredNamedUsers, Set<String> configuredConcurrentUsers, boolean valid) {
/*  88 */     this(product, serverUsers, configuredNamedUsers, configuredConcurrentUsers);
/*  89 */     this.valid = valid;
/*  90 */     this.validated = true;
/*     */   }
/*     */ 
/*     */   
/*     */   public class Status
/*     */   {
/*     */     public static final String OK_STATUS = "OK";
/*     */     
/*     */     public static final String INFO_STATUS = "INFO";
/*     */     
/*     */     public static final String INVALID = "INVALID";
/*     */     
/*     */     public static final String WARNING = "WARNING";
/*     */     private String status;
/*     */     private String message;
/*     */     
/*     */     public String getStatus() {
/* 107 */       return this.status;
/*     */     }
/*     */     
/*     */     public void setStatus(String status) {
/* 111 */       this.status = status;
/*     */     }
/*     */     
/*     */     public String getMessage() {
/* 115 */       return this.message;
/*     */     }
/*     */     
/*     */     public void setMessage(String message) {
/* 119 */       this.message = message;
/*     */     }
/*     */ 
/*     */     
/*     */     public String toString() {
/* 124 */       return License.this.getProductName() + " License - [" + License.this.getProductName() + "] " + this.status + this.message;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public String getEmail() {
/* 130 */     return this.email;
/*     */   }
/*     */   
/*     */   public void setEmail(String email) {
/* 134 */     this.email = email;
/*     */   }
/*     */   
/*     */   public String getSignature() {
/* 138 */     return this.signature;
/*     */   }
/*     */   
/*     */   public void setSignature(String signature) {
/* 142 */     this.signature = signature;
/*     */   }
/*     */   
/*     */   public String getProduct() {
/* 146 */     return this.product;
/*     */   }
/*     */   
/*     */   public void setProduct(String product) {
/* 150 */     this.product = product;
/*     */   }
/*     */   
/*     */   public String getLicenseType() {
/* 154 */     return this.licenseType;
/*     */   }
/*     */   
/*     */   public void setLicenseType(String licenseType) {
/* 158 */     this.licenseType = licenseType;
/*     */   }
/*     */   
/*     */   public Date getExpires() {
/* 162 */     return this.expires;
/*     */   }
/*     */   
/*     */   public void setExpires(Date expires) {
/* 166 */     this.expires = expires;
/*     */   }
/*     */   
/*     */   public void setExpires(String date) throws ParseException {
/* 170 */     this.expires = (new SimpleDateFormat("yyyy-MM-dd")).parse(date);
/*     */   }
/*     */   
/*     */   public Date getMaintenanceExpires() {
/* 174 */     return this.maintenanceExpires;
/*     */   }
/*     */   
/*     */   public void setMaintenanceExpires(Date maintenanceExpires) {
/* 178 */     this.maintenanceExpires = maintenanceExpires;
/*     */   }
/*     */   
/*     */   public void setMaintenanceExpires(String date) throws ParseException {
/* 182 */     this.maintenanceExpires = (new SimpleDateFormat("yyyy-MM-dd")).parse(date);
/*     */   }
/*     */   
/*     */   public String getBaseUrl() {
/* 186 */     return this.baseUrl;
/*     */   }
/*     */   
/*     */   public void setBaseUrl(String baseUrl) {
/* 190 */     this.baseUrl = baseUrl;
/*     */   }
/*     */ 
/*     */   
/*     */   public String toString() {
/* 195 */     return EXPORT.toJson(this).toString();
/*     */   }
/*     */   
/*     */   public String toSigningString() {
/* 199 */     return SIGN.toJson(this).toString();
/*     */   }
/*     */   
/*     */   public String toStringWithoutSignature() {
/* 203 */     return toString().replaceAll("signature.*", " --- SIGNATURE REMOVED / HIDDEN ---");
/*     */   }
/*     */   
/* 206 */   public License(String product, int serverUsers, Set<String> configuredNamedUsers, Set<String> configuredConcurrentUsers) { this.configuredConcurrentUsers = Collections.emptySet();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 256 */     this.validated = false;
/* 257 */     this.valid = false; this.product = product; setNumberOfUsersOnServer(serverUsers); setConfiguredConcurrentUsers(configuredConcurrentUsers); setConfiguredNamedUsers(configuredNamedUsers); } public License() { this.configuredConcurrentUsers = Collections.emptySet(); this.validated = false; this.valid = false; }
/*     */   public void setConfiguredConcurrentUsers(Set<String> configuredConcurrentUsers) { this.configuredConcurrentUsers = (configuredConcurrentUsers != null) ? new HashSet<>(configuredConcurrentUsers) : Collections.<String>emptySet(); }
/*     */   public void setLoggedInConcurrentProductUsers(Set<String> loggedInUsers) { this.loggedInUsers = (loggedInUsers != null) ? new HashSet<>(loggedInUsers) : Collections.<String>emptySet(); }
/* 260 */   public License withConcurentSupport(Supplier<Set<String>> loggedInUsersSupplier) { this.loggedInUsersSupplier = loggedInUsersSupplier; return this; } public String getNamedUsers() { return this.namedUsers; } public void setNamedUsers(String namedUsers) { this.namedUsers = namedUsers; } public boolean isValid() { if (!this.validated) {
/* 261 */       String sigStr = this.signature;
/* 262 */       this.signature = null;
/*     */       try {
/* 264 */         this.valid = false;
/* 265 */         byte[] data = toSigningString().getBytes("UTF8");
/* 266 */         Signature sig = Signature.getInstance("MD5WithRSA");
/* 267 */         sig.initVerify(getPublic());
/* 268 */         sig.update(data);
/* 269 */         this.valid = sig.verify(Base64.getDecoder().decode(sigStr));
/* 270 */       } catch (Exception e) {
/* 271 */         return false;
/*     */       } finally {
/* 273 */         this.signature = sigStr;
/* 274 */         this.validated = true;
/*     */       } 
/*     */     } 
/* 277 */     return this.valid; }
/*     */   public String getConcurrentUsers() { return this.concurrentUsers; }
/*     */   public void setConcurrentUsers(String concurrentUsers) { this.concurrentUsers = concurrentUsers; }
/*     */   public String getLicensee() { return this.licensee; }
/* 281 */   public void setLicensee(String licensee) { this.licensee = licensee; } public String getServer() { return this.server; } public void setServer(String server) { this.server = server; } public boolean isMaintenanceExpired() { if (this.maintenanceExpires != null && this.maintenanceExpires.getTime() < System.currentTimeMillis()) {
/* 282 */       return true;
/*     */     }
/* 284 */     return false; }
/*     */ 
/*     */   
/*     */   private String getProductName() {
/* 288 */     if (this.product != null && this.product.equals("Nextedy Gantt Widgets")) {
/* 289 */       return "Nextedy GANTT";
/*     */     }
/* 291 */     return this.product;
/*     */   }
/*     */   
/*     */   public Status getStatus() {
/* 295 */     return getStatus(false);
/*     */   }
/*     */ 
/*     */   
/*     */   public Status getStatus(boolean serverUsersOnly) {
/* 300 */     Status status = new Status();
/* 301 */     MessageCompositor compositor = new MessageCompositor(getProductName(), this.numUsers, this.configuredNamedUsers);
/*     */ 
/*     */     
/*     */     try {
/* 305 */       if (!isValid()) {
/* 306 */         status.status = "INVALID";
/* 307 */         status.message = compositor.invalidLicense();
/* 308 */         return status;
/*     */       } 
/*     */ 
/*     */       
/* 312 */       if (this.checkProduct == null) {
/* 313 */         throw new RuntimeException("invalid state, check product not set");
/*     */       }
/* 315 */       if (!this.product.equals(this.checkProduct)) {
/* 316 */         status.status = "INVALID";
/* 317 */         status.message = compositor.wrongProduct(this.checkProduct);
/* 318 */         return status;
/*     */       } 
/*     */       
/* 321 */       long now = System.currentTimeMillis();
/*     */ 
/*     */       
/* 324 */       if (this.expires != null && this.expires.getTime() < now) {
/* 325 */         status.status = "INVALID";
/* 326 */         status.message = compositor.expired();
/* 327 */         return status;
/*     */       } 
/*     */ 
/*     */       
/* 331 */       if (this.maintenanceExpires != null && this.maintenanceExpires.getTime() <= this.releaseDate.getTime()) {
/* 332 */         status.status = "INVALID";
/* 333 */         status.message = compositor.maintenanceExpired(this.releaseDate, this.maintenanceExpires);
/* 334 */         return status;
/*     */       } 
/*     */ 
/*     */       
/* 338 */       int namedCount = 0;
/* 339 */       if (this.namedUsers != null && this.namedUsers.trim().length() > 0) {
/* 340 */         namedCount = Integer.parseInt(this.namedUsers);
/* 341 */         if (namedCount == -1) {
/* 342 */           namedCount = Integer.MAX_VALUE;
/*     */         }
/*     */       } 
/*     */       
/* 346 */       int serverCount = 0;
/* 347 */       if (this.serverUsers != null && this.serverUsers.trim().length() > 0) {
/* 348 */         serverCount = Integer.parseInt(this.serverUsers);
/* 349 */         if (serverCount == -1) {
/* 350 */           serverCount = Integer.MAX_VALUE;
/*     */         }
/*     */       } else {
/* 353 */         serverCount = namedCount;
/* 354 */         namedCount = -1;
/*     */       } 
/*     */ 
/*     */       
/* 358 */       if (!serverUsersOnly && namedCount == -1) {
/* 359 */         if (serverCount > 0 && serverCount < this.numUsers) {
/* 360 */           status.status = "INVALID";
/* 361 */           status.message = compositor.serverUsersTooLow(serverCount);
/* 362 */           return status;
/*     */         } 
/*     */       } else {
/* 365 */         if (!serverUsersOnly && namedCount > 0 && this.configuredNamedUsers == null) {
/* 366 */           status.status = "INVALID";
/* 367 */           status.message = compositor.namedUsersMissingConfig(namedCount);
/* 368 */           return status;
/*     */         } 
/* 370 */         if (!serverUsersOnly && namedCount > 0 && namedCount < this.configuredNamedUsers.size()) {
/* 371 */           status.status = "INVALID";
/* 372 */           status.message = compositor.namedUsersTooLow(namedCount);
/* 373 */           return status;
/*     */         } 
/* 375 */         if (serverCount > 0 && serverCount < this.numUsers) {
/* 376 */           status.status = "INVALID";
/* 377 */           status.message = compositor.serverUsersTooLow(serverCount);
/* 378 */           return status;
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 383 */       if (this.licenseType != null && this.licenseType.equals("None")) {
/* 384 */         status.status = "WARNING";
/* 385 */         status.message = compositor.noLicense();
/* 386 */         return status;
/*     */       } 
/*     */ 
/*     */       
/* 390 */       int concurrentCount = 0;
/* 391 */       if (this.concurrentUsers != null && this.concurrentUsers.trim().length() > 0) {
/* 392 */         concurrentCount = Integer.parseInt(this.concurrentUsers);
/* 393 */         if (concurrentCount == -1) {
/* 394 */           concurrentCount = Integer.MAX_VALUE;
/*     */         }
/*     */       } 
/* 397 */       if (!serverUsersOnly && concurrentCount > 0 && !this.configuredConcurrentUsers.isEmpty()) {
/*     */         try {
/* 399 */           setLoggedInConcurrentProductUsers(this.loggedInUsersSupplier.get());
/* 400 */           if (this.loggedInUsers.size() > concurrentCount) {
/* 401 */             status.status = "INFO";
/* 402 */             status.message = compositor.concurrentWarning(this.loggedInUsers.size(), concurrentCount);
/* 403 */             return status;
/*     */           } 
/* 405 */         } catch (Exception e) {
/* 406 */           status.status = "INVALID";
/* 407 */           status.message = compositor.internalError();
/* 408 */           log.error(e.getLocalizedMessage(), e);
/* 409 */           return status;
/*     */         } 
/*     */       }
/*     */ 
/*     */       
/* 414 */       status.status = "OK";
/* 415 */       status.message = compositor.ok(serverCount, namedCount, concurrentCount, this.numUsers, this.configuredNamedUsers.size(), this.loggedInUsers.size());
/* 416 */     } catch (Exception e) {
/* 417 */       log.error(e.getLocalizedMessage(), e);
/* 418 */       status.status = "INVALID";
/* 419 */       status.message = "Invalid License: The " + getProductName() + " license is invalid!";
/*     */     } 
/* 421 */     return status;
/*     */   }
/*     */   
/*     */   public void sign(PrivateKey pk) {
/* 425 */     this.signature = null;
/*     */     try {
/* 427 */       byte[] data = toSigningString().getBytes("UTF8");
/* 428 */       Signature sig = Signature.getInstance("MD5WithRSA");
/* 429 */       sig.initSign(pk);
/* 430 */       sig.update(data);
/* 431 */       byte[] signatureBytes = sig.sign();
/* 432 */       String signature = Base64.getEncoder().encodeToString(signatureBytes);
/* 433 */       setSignature(signature);
/* 434 */     } catch (Exception e) {
/* 435 */       throw new RuntimeException();
/*     */     } 
/*     */   }
/*     */   
/*     */   public static License parse(String lic) {
/* 440 */     return (License)EXPORT.fromJson(lic, License.class);
/*     */   }
/*     */   
/*     */   private static PublicKey getPublic() throws Exception {
/* 444 */     byte[] keyBytes = Base64.getDecoder().decode(PUBLIC_KEY);
/* 445 */     X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
/* 446 */     KeyFactory kf = KeyFactory.getInstance("RSA");
/* 447 */     return kf.generatePublic(spec);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public String getCheckProduct() {
/* 453 */     return this.checkProduct;
/*     */   }
/*     */   
/*     */   public void setCheckProduct(String checkProduct) {
/* 457 */     this.checkProduct = checkProduct;
/*     */   }
/*     */   
/*     */   public Date getReleaseDate() {
/* 461 */     return this.releaseDate;
/*     */   }
/*     */   
/*     */   public void setReleaseDate(String releaseDate) throws ParseException {
/* 465 */     this.releaseDate = (new SimpleDateFormat("yyyy-MM-dd")).parse(releaseDate);
/*     */   }
/*     */   
/*     */   private void notifyUsageMonitor() {
/* 469 */     if (this.concurrentUsers == null || this.concurrentUsers.trim().length() == 0) {
/*     */       return;
/*     */     }
/*     */     
/* 473 */     int limit = Integer.parseInt(this.concurrentUsers);
/* 474 */     if (limit == 0) {
/*     */       return;
/*     */     }
/*     */     
/* 478 */     UsageMonitor monitor = UsageMonitor.getInstance();
/* 479 */     if (!monitor.isRunning()) {
/* 480 */       monitor.run(
/* 481 */           this.checkProduct, () -> {
/*     */             
/*     */             try {
/*     */               return Integer.valueOf(((Set)this.loggedInUsersSupplier.get()).size());
/* 485 */             } catch (Exception e) {
/*     */               return Integer.valueOf(0);
/*     */             } 
/*     */           });
/*     */     }
/* 490 */     monitor.update(limit);
/*     */   }
/*     */   
/*     */   public boolean isActiveUser(String user) {
/* 494 */     notifyUsageMonitor();
/* 495 */     int serverUsersCount = 0;
/* 496 */     if (this.serverUsers != null && this.serverUsers.trim().length() > 0) {
/* 497 */       serverUsersCount = Integer.parseInt(this.serverUsers);
/* 498 */       if (serverUsersCount == -1) {
/* 499 */         serverUsersCount = Integer.MAX_VALUE;
/*     */       }
/*     */     } 
/* 502 */     if (serverUsersCount == 0)
/*     */     {
/* 504 */       return true;
/*     */     }
/*     */     
/* 507 */     int namedUsersCount = 0;
/* 508 */     if (this.namedUsers != null && this.namedUsers.trim().length() > 0) {
/* 509 */       namedUsersCount = Integer.parseInt(this.namedUsers);
/* 510 */       if (namedUsersCount == -1)
/*     */       {
/* 512 */         return true;
/*     */       }
/*     */     } 
/*     */     
/* 516 */     int concUsersCount = 0;
/* 517 */     if (this.concurrentUsers != null && this.concurrentUsers.trim().length() > 0) {
/* 518 */       concUsersCount = Integer.parseInt(this.concurrentUsers);
/* 519 */       if (concUsersCount == -1)
/*     */       {
/* 521 */         return true;
/*     */       }
/*     */     } 
/*     */     
/* 525 */     if (this.configuredNamedUsers != null && 
/* 526 */       this.configuredNamedUsers.contains(user) && 
/* 527 */       namedUsersCount > 0) {
/* 528 */       return true;
/*     */     }
/*     */     
/* 531 */     if (this.configuredConcurrentUsers != null && 
/* 532 */       this.configuredConcurrentUsers.contains(user) && 
/* 533 */       concUsersCount > 0) {
/* 534 */       return true;
/*     */     }
/*     */     
/* 537 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public License getRedactedLicense() {
/* 542 */     if ("None".equals(this.licenseType)) {
/* 543 */       return this;
/*     */     }
/* 545 */     License redLicense = new License();
/* 546 */     redLicense.email = this.email;
/* 547 */     redLicense.expires = this.expires;
/* 548 */     redLicense.licenseType = this.licenseType;
/* 549 */     redLicense.licensee = this.licensee;
/* 550 */     redLicense.maintenanceExpires = this.maintenanceExpires;
/* 551 */     redLicense.serverUsers = this.serverUsers;
/* 552 */     redLicense.namedUsers = this.namedUsers;
/* 553 */     redLicense.concurrentUsers = this.concurrentUsers;
/* 554 */     redLicense.product = this.product;
/* 555 */     redLicense.server = this.server;
/* 556 */     redLicense.signature = "--- SIGNATURE REMOVED / HIDDEN ---";
/* 557 */     return redLicense;
/*     */   }
/*     */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\License.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
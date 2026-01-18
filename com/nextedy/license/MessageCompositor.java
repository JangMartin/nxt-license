/*     */ package com.nextedy.license;
/*     */ 
/*     */ import java.text.DateFormat;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Date;
/*     */ import java.util.List;
/*     */ import java.util.Set;
/*     */ 
/*     */ public class MessageCompositor
/*     */ {
/*     */   private final String productName;
/*     */   private final int numUsers;
/*     */   private final Set<String> configuredNamedUsers;
/*  15 */   private final DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
/*     */   
/*     */   public MessageCompositor(String productName, int numUsers, Set<String> configuredNamedUsers) {
/*  18 */     this.productName = productName;
/*  19 */     this.numUsers = numUsers;
/*  20 */     this.configuredNamedUsers = configuredNamedUsers;
/*     */   }
/*     */   
/*     */   public String invalidLicense() {
/*  24 */     return String.format("Invalid License: The %s license is invalid!", new Object[] { this.productName });
/*     */   }
/*     */   
/*     */   public String wrongProduct(String checkProduct) {
/*  28 */     return String.format(
/*  29 */         "Invalid License: The license is not generated for the product '%s' but for product '%s'.", new Object[] {
/*  30 */           checkProduct, this.productName });
/*     */   }
/*     */   
/*     */   public String expired() {
/*  34 */     return String.format(
/*  35 */         "License expired: You are now using the unlicensed copy of '%s'. There are %d users who have the 'users' role in your Polarion.", new Object[] {
/*  36 */           this.productName, Integer.valueOf(this.numUsers) });
/*     */   }
/*     */   
/*     */   public String maintenanceExpired(Date releaseDate, Date maintenanceExpires) {
/*  40 */     return String.format(
/*  41 */         "Invalid License: The license is not valid for the product '%s' released on %s. Your maintenance ends: %s.", new Object[] {
/*  42 */           this.productName, this.df.format(releaseDate), this.df.format(maintenanceExpires) });
/*     */   }
/*     */   
/*     */   public String serverUsersTooLow(int serverCount) {
/*  46 */     return String.format(
/*  47 */         "Invalid License: You have licensed '%s' for %d server users, but there are %d users who have the 'users' role in your Polarion.", new Object[] {
/*  48 */           this.productName, Integer.valueOf(serverCount), Integer.valueOf(this.numUsers) });
/*     */   }
/*     */   
/*     */   public String namedUsersMissingConfig(int namedCount) {
/*  52 */     return String.format(
/*  53 */         "Invalid License: The %s license is set up for %d active users, but the named active users have not been configured.", new Object[] {
/*  54 */           this.productName, Integer.valueOf(namedCount) });
/*     */   }
/*     */   
/*     */   public String namedUsersTooLow(int namedCount) {
/*  58 */     return String.format(
/*  59 */         "Invalid License: The %s license is set up for %d active users, but there are %d active users configured.", new Object[] {
/*  60 */           this.productName, Integer.valueOf(namedCount), Integer.valueOf(this.configuredNamedUsers.size()) });
/*     */   }
/*     */   
/*     */   public String noLicense() {
/*  64 */     return String.format(
/*  65 */         "No License: '%s' can only be viewed in read-only mode. There are %d users who have the 'users' role in your Polarion.", new Object[] {
/*  66 */           this.productName, Integer.valueOf(this.numUsers) });
/*     */   }
/*     */   
/*     */   public String concurrentWarning(int loggedIn, int maxSeats) {
/*  70 */     return String.format(
/*  71 */         "Concurrent License Warning: %d users are logged in, but only %d concurrent seats are licensed for: %s", new Object[] {
/*  72 */           Integer.valueOf(loggedIn), Integer.valueOf(maxSeats), this.productName
/*     */         });
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public String ok(int serverCount, int namedCount, int concurrentCount, int numUsers, int configuredNamedCount, int loggedInCount) {
/*  82 */     if (serverCount == Integer.MAX_VALUE || 
/*  83 */       namedCount == Integer.MAX_VALUE || 
/*  84 */       concurrentCount == Integer.MAX_VALUE) {
/*  85 */       return "The " + this.productName + " license is set up for all of your Polarion users.";
/*     */     }
/*     */     
/*  88 */     List<String> confParts = new ArrayList<>(3);
/*  89 */     List<String> useParts = new ArrayList<>(3);
/*     */     
/*  91 */     int firstNumber = -1;
/*  92 */     if (concurrentCount > 0) {
/*  93 */       confParts.add("" + concurrentCount + " concurrent " + concurrentCount);
/*  94 */       useParts.add("" + loggedInCount + " logged-in " + loggedInCount);
/*  95 */       firstNumber = loggedInCount;
/*     */     } 
/*     */     
/*  98 */     if (namedCount > 0) {
/*  99 */       confParts.add("" + namedCount + " named " + namedCount);
/* 100 */       useParts.add("" + 
/* 101 */           configuredNamedCount + " named " + configuredNamedCount + " configured");
/* 102 */       if (firstNumber == -1) {
/* 103 */         firstNumber = configuredNamedCount;
/*     */       }
/*     */     } 
/*     */     
/* 107 */     if (serverCount > 0) {
/* 108 */       confParts.add("" + serverCount + " server " + serverCount);
/* 109 */       useParts.add("" + 
/* 110 */           numUsers + " " + numUsers + " who have the 'users' role in your Polarion");
/* 111 */       if (firstNumber == -1) {
/* 112 */         firstNumber = numUsers;
/*     */       }
/*     */     } 
/*     */     
/* 116 */     String configured = confParts.isEmpty() ? "no users are configured" : join(confParts);
/*     */     
/* 118 */     String usage = 
/* 119 */       useParts.isEmpty() ? 
/* 120 */       "" : (" There " + (
/* 121 */       (firstNumber == 1) ? "is " : "are ") + join(useParts) + ".");
/*     */     
/* 123 */     return "The " + this.productName + " license is set up for " + configured + "." + usage;
/*     */   }
/*     */   
/*     */   private String userOrUsers(int number) {
/* 127 */     return (number == 1) ? "user" : "users";
/*     */   }
/*     */   
/*     */   private static String join(List<String> parts) {
/* 131 */     int n = parts.size();
/* 132 */     if (n == 0) {
/* 133 */       return "";
/*     */     }
/* 135 */     if (n == 1) {
/* 136 */       return parts.get(0);
/*     */     }
/* 138 */     if (n == 2) {
/* 139 */       return (String)parts.get(0) + " and " + (String)parts.get(0);
/*     */     }
/* 141 */     String allButLast = String.join(", ", parts.subList(0, n - 1));
/* 142 */     return allButLast + ", and " + allButLast;
/*     */   }
/*     */   
/*     */   public String internalError() {
/* 146 */     return "An internal error occured while retrieving user information.";
/*     */   }
/*     */ 
/*     */   
/*     */   public String toString() {
/* 151 */     return "";
/*     */   }
/*     */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\MessageCompositor.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
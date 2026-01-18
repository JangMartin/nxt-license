/*    */ package com.nextedy.license;
/*    */ 
/*    */ import java.util.HashSet;
/*    */ import java.util.Set;
/*    */ 
/*    */ public class TestLicense {
/*    */   public static class TestLic
/*    */     extends License {
/*    */     public TestLic(String product, int serverUsers, Set<String> configuredNamedUsers, Set<String> configuredConcurrentUsers) {
/* 10 */       super(product, serverUsers, configuredNamedUsers, configuredConcurrentUsers, true);
/*    */     }
/*    */     
/*    */     public boolean isValid() {
/* 14 */       return true;
/*    */     }
/*    */   }
/*    */   
/*    */   public static void main(String[] args) {
/* 19 */     Set<String> users = new HashSet<>();
/* 20 */     for (int i = 0; i < 10; i++) {
/* 21 */       users.add("u" + i);
/*    */     }
/* 23 */     Set<String> users11 = new HashSet<>();
/* 24 */     for (int j = 0; j < 11; j++) {
/* 25 */       users11.add("u" + j);
/*    */     }
/* 27 */     Set<String> usersNo = new HashSet<>();
/*    */     
/* 29 */     TestLic lic = new TestLic("Nextedy GANTT", 100, users, users);
/* 30 */     lic.setCheckProduct("Nextedy GANTT");
/* 31 */     lic.setNumberOfUsersOnServer(100);
/* 32 */     lic.setServerUsers("100");
/*    */ 
/*    */     
/* 35 */     printLic(lic, true);
/*    */     
/* 37 */     lic.setNumberOfUsersOnServer(101);
/* 38 */     printLic(lic, false);
/* 39 */     lic.setNumberOfUsersOnServer(100);
/*    */ 
/*    */     
/* 42 */     lic.setNamedUsers("10");
/* 43 */     printLic(lic, true);
/*    */     
/* 45 */     lic.setNumberOfUsersOnServer(101);
/* 46 */     printLic(lic, false);
/* 47 */     lic.setNumberOfUsersOnServer(100);
/*    */     
/* 49 */     lic.setConfiguredNamedUsers(users11);
/* 50 */     printLic(lic, false);
/*    */     
/* 52 */     lic.setNamedUsers("10");
/* 53 */     lic.setNumberOfUsersOnServer(101);
/* 54 */     printLic(lic, false);
/* 55 */     lic.setNumberOfUsersOnServer(100);
/*    */     
/* 57 */     lic.setConfiguredNamedUsers(null);
/* 58 */     printLic(lic, false);
/*    */ 
/*    */ 
/*    */     
/* 62 */     lic.setConcurrentUsers("10");
/* 63 */     lic.setConfiguredNamedUsers(users);
/* 64 */     lic.setConfiguredConcurrentUsers(users);
/* 65 */     printLic(lic, true);
/*    */     
/* 67 */     lic.setLoggedInConcurrentProductUsers(users);
/* 68 */     printLic(lic, true);
/*    */     
/* 70 */     lic.setLoggedInConcurrentProductUsers(users11);
/* 71 */     printLic(lic, true);
/*    */   }
/*    */ 
/*    */   
/*    */   private static void printLic(License lic, boolean ok) {
/* 76 */     System.out.println(ok ? "--- OK" : "--- KO");
/* 77 */     System.out.println(lic.getStatus());
/* 78 */     if (lic.getStatus().getStatus().equals("INVALID") && ok) {
/* 79 */       System.err.println("=========== WRONG =========");
/*    */     }
/* 81 */     if (!lic.getStatus().getStatus().equals("INVALID") && !ok)
/* 82 */       System.err.println("=========== WRONG ========="); 
/*    */   }
/*    */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\TestLicense.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
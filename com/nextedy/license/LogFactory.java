/*    */ package com.nextedy.license;
/*    */ 
/*    */ import com.polarion.core.util.logging.Logger;
/*    */ 
/*    */ public class LogFactory {
/*    */   public static Logger getLogger(Class clazz) {
/*    */     Logger l;
/*    */     try {
/*  9 */       l = Logger.getLogger(clazz);
/* 10 */     } catch (NoSuchMethodError e) {
/*    */ 
/*    */       
/* 13 */       l = Logger.getLogger(clazz);
/*    */     } 
/* 15 */     return l;
/*    */   }
/*    */   
/*    */   public static Logger getLogger(String className) {
/* 19 */     Logger l = null;
/*    */     try {
/* 21 */       l = Logger.getLogger(className);
/* 22 */     } catch (NoSuchMethodError e1) {
/*    */       try {
/* 24 */         l = Logger.getLogger(className);
/* 25 */       } catch (NoSuchMethodError noSuchMethodError) {}
/*    */     } 
/*    */     
/* 28 */     return l;
/*    */   }
/*    */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\LogFactory.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
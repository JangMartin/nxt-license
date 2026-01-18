/*     */ package com.nextedy.license;
/*     */ 
/*     */ import com.polarion.core.util.logging.Logger;
/*     */ import java.io.BufferedReader;
/*     */ import java.io.File;
/*     */ import java.io.FileFilter;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.IOException;
/*     */ import java.io.InputStream;
/*     */ import java.io.InputStreamReader;
/*     */ import java.io.Reader;
/*     */ import java.nio.charset.Charset;
/*     */ import java.nio.charset.StandardCharsets;
/*     */ import java.nio.file.CopyOption;
/*     */ import java.nio.file.Files;
/*     */ import java.nio.file.StandardCopyOption;
/*     */ import java.text.ParseException;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Date;
/*     */ import java.util.Set;
/*     */ 
/*     */ 
/*     */ public class LicenseManager
/*     */ {
/*  25 */   private static final Logger log = LogFactory.getLogger(LicenseManager.class);
/*     */   
/*  27 */   private static final Logger polarionLicensingLog = LogFactory.getLogger("PolarionLicensing");
/*     */ 
/*     */   
/*  30 */   private String currentLicenseMessage = null;
/*  31 */   private License license = null;
/*  32 */   private License FALLBACK_LIC = null;
/*     */   
/*     */   private String licFile;
/*     */   
/*     */   private String product;
/*     */   private String releaseDate;
/*  38 */   private int serverUsers = 0;
/*  39 */   private Set<String> configuredNamedUsers = null;
/*  40 */   private Set<String> configuredConcurrentUsers = null;
/*     */   
/*     */   public LicenseManager(String product, String releaseDate, int serverUsers, Set<String> configuredNamedUsers, Set<String> configuredConcurrentUsers, String licFile) {
/*  43 */     this.FALLBACK_LIC = new License(product, serverUsers, configuredNamedUsers, configuredConcurrentUsers)
/*     */       {
/*     */         public boolean isValid() {
/*  46 */           return true;
/*     */         }
/*     */ 
/*     */         
/*     */         public boolean isActiveUser(String user) {
/*  51 */           return false;
/*     */         }
/*     */ 
/*     */         
/*     */         public String getLicensee() {
/*  56 */           return "Fallback";
/*     */         }
/*     */       };
/*  59 */     this.FALLBACK_LIC.setLicenseType("None");
/*  60 */     this.FALLBACK_LIC.setProduct(product);
/*  61 */     this.FALLBACK_LIC.setCheckProduct(product);
/*     */     try {
/*  63 */       this.FALLBACK_LIC.setReleaseDate(releaseDate);
/*  64 */     } catch (ParseException e) {
/*  65 */       log.error(e.getLocalizedMessage(), e);
/*     */     } 
/*  67 */     this.licFile = licFile;
/*  68 */     this.product = product;
/*  69 */     this.releaseDate = releaseDate;
/*  70 */     this.serverUsers = serverUsers;
/*  71 */     this.configuredNamedUsers = configuredNamedUsers;
/*  72 */     this.configuredConcurrentUsers = configuredConcurrentUsers;
/*     */   }
/*     */   
/*     */   public static void handleLicenseSaving(String licFile, String licenseJSON) throws IOException {
/*  76 */     String home = System.getProperty("com.polarion.home");
/*  77 */     File licenseDir = new File(home, "license");
/*     */     
/*  79 */     if (!licenseDir.exists() || !licenseDir.isDirectory()) {
/*  80 */       throw new IOException("No such directory " + licenseDir.getPath());
/*     */     }
/*     */     
/*  83 */     File[] matchingFiles = 
/*  84 */       licenseDir.listFiles(pathname -> (pathname.isFile() && pathname.getName().contains(paramString)));
/*     */     
/*  86 */     if (matchingFiles != null && matchingFiles.length > 0) {
/*  87 */       backupAndRewriteFile(matchingFiles[0], licenseJSON);
/*     */     } else {
/*  89 */       File newLicenseFile = new File(licenseDir, licFile);
/*  90 */       writeToFile(newLicenseFile, licenseJSON);
/*     */     } 
/*     */   }
/*     */   
/*     */   private static void backupAndRewriteFile(File originalFile, String content) throws IOException {
/*  95 */     String timestamp = (new SimpleDateFormat("yyyyMMdd_HHmmss")).format(new Date());
/*     */     
/*  97 */     String name = originalFile.getName();
/*  98 */     int dotIndex = name.lastIndexOf('.');
/*  99 */     String baseName = (dotIndex == -1) ? name : name.substring(0, dotIndex);
/* 100 */     String extension = (dotIndex == -1) ? "" : name.substring(dotIndex);
/*     */     
/* 102 */     File backupFile = new File(originalFile.getParent(), baseName + "_" + baseName + timestamp);
/* 103 */     Files.copy(originalFile.toPath(), backupFile.toPath(), new CopyOption[] { StandardCopyOption.REPLACE_EXISTING });
/* 104 */     if (!originalFile.delete()) {
/* 105 */       throw new IOException("Failed to delete original license file.");
/*     */     }
/*     */     
/* 108 */     writeToFile(originalFile, content);
/*     */   }
/*     */   private static void writeToFile(File file, String content) throws IOException {
/*     */     try {
/* 112 */       Exception exception2, exception1 = null;
/*     */     }
/* 114 */     catch (IOException e) {
/* 115 */       log.error(e.getLocalizedMessage(), e);
/* 116 */       throw new IOException("Failed to write to file: " + e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   private InputStream getLicenseStream() {
/* 121 */     String home = System.getProperty("com.polarion.home");
/* 122 */     String licenseFolder = "license";
/*     */     try {
/* 124 */       FileFilter licenseFilter = 
/* 125 */         new FileFilter()
/*     */         {
/*     */           public boolean accept(File pathname) {
/* 128 */             return (pathname.isFile() && pathname.getName().contains(LicenseManager.this.licFile));
/*     */           }
/*     */         };
/* 131 */       File f = new File(home, licenseFolder);
/* 132 */       if (!f.exists() || !f.isDirectory()) {
/* 133 */         return null;
/*     */       }
/* 135 */       File[] licFiles = f.listFiles(licenseFilter); File[] arrayOfFile1;
/* 136 */       if ((arrayOfFile1 = licFiles).length != 0) { File lic = arrayOfFile1[0];
/* 137 */         return new FileInputStream(lic); }
/*     */     
/* 139 */     } catch (Exception e) {
/* 140 */       log.error(e.getLocalizedMessage(), e);
/*     */     } 
/* 142 */     return null;
/*     */   }
/*     */   
/*     */   public License getLicense() {
/* 146 */     if (this.license == null) {
/*     */       
/* 148 */       try { InputStream inputStream = getLicenseStream();
/*     */         
/* 150 */         if (inputStream == null) {
/* 151 */           return this.FALLBACK_LIC;
/*     */         }
/*     */         
/* 154 */         StringBuilder textBuilder = new StringBuilder();
/* 155 */         Reader reader = 
/* 156 */           new BufferedReader(
/* 157 */             new InputStreamReader(inputStream, Charset.forName(StandardCharsets.UTF_8.name())));
/*     */         
/* 159 */         int c = 0;
/* 160 */         while ((c = reader.read()) != -1) {
/* 161 */           textBuilder.append((char)c);
/*     */         }
/* 163 */         inputStream.close();
/* 164 */         this.license = License.parse(textBuilder.toString());
/* 165 */         this.license.setCheckProduct(this.product);
/* 166 */         this.license.setReleaseDate(this.releaseDate);
/* 167 */         this.license.setNumberOfUsersOnServer(this.serverUsers);
/*     */          }
/*     */       
/* 170 */       catch (Exception e)
/* 171 */       { log.error(e.getLocalizedMessage(), e);
/* 172 */         return this.FALLBACK_LIC; }
/*     */       finally
/* 174 */       { String str = (this.license == null) ? "Nextedy Fallback License loaded" : ("Nextedy License loaded: " + 
/* 175 */           this.license.toStringWithoutSignature());
/*     */         
/* 177 */         if (polarionLicensingLog != null && !str.equals(this.currentLicenseMessage))
/* 178 */         { polarionLicensingLog.info(str);
/* 179 */           this.currentLicenseMessage = str; }  }  String newLicenseMessage = (this.license == null) ? "Nextedy Fallback License loaded" : ("Nextedy License loaded: " + this.license.toStringWithoutSignature()); if (polarionLicensingLog != null && !newLicenseMessage.equals(this.currentLicenseMessage)) { polarionLicensingLog.info(newLicenseMessage); this.currentLicenseMessage = newLicenseMessage; }
/*     */     
/*     */     } 
/*     */     
/* 183 */     return this.license;
/*     */   }
/*     */   
/*     */   public void reloadLicense(int serverUsers, Set<String> configuredNamedUsers, Set<String> configuredConcurrentUsers) {
/* 187 */     this.serverUsers = serverUsers;
/* 188 */     this.configuredNamedUsers = configuredNamedUsers;
/* 189 */     this.configuredConcurrentUsers = configuredConcurrentUsers;
/* 190 */     this.license = null;
/*     */   }
/*     */ }


/* Location:              D:\com.nextedy.polarion.checklist_25.12.0.202512221101\webapp\WEB-INF\nxt-license.jar!\com\nextedy\license\LicenseManager.class
 * Java compiler version: 11 (55.0)
 * JD-Core Version:       1.1.3
 */
# راهنمای امضای نسخه Release در GitHub

## نکته امنیتی
فایل `release.p12` و رمزهای آن را داخل مخزن عمومی GitHub قرار ندهید و برای کسی ارسال نکنید. فایل کلید را در چند محل امن و آفلاین پشتیبان‌گیری کنید.

## ساخت کلید جدید (فقط اگر این اولین انتشار است)
در CMD یا PowerShell ویندوز، با نصب JDK، دستور زیر را اجرا کنید:

```powershell
keytool -genkeypair -v -keystore lumen-release.p12 -storetype PKCS12 -alias lumen -keyalg RSA -keysize 2048 -validity 10000
```

رمز را خودتان انتخاب کنید و در جای امن نگه دارید. اگر برنامه قبلاً با کلید دیگری منتشر شده، کلید جدید نسازید؛ برای به‌روزرسانی باید کلید انتشار قبلی را استفاده کنید.

## تبدیل به Base64 در PowerShell
در پوشه‌ای که `lumen-release.p12` قرار دارد اجرا کنید:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\lumen-release.p12))) | Set-Clipboard
```

مقدار Clipboard را مستقیماً در GitHub Secret قرار دهید. آن را در چت یا کد عمومی قرار ندهید.

## افزودن GitHub Secrets
در مخزن GitHub به مسیر Settings → Secrets and variables → Actions → New repository secret بروید و این موارد را بسازید:

- `KEYSTORE_B64`: رشته Base64 فایل `lumen-release.p12`
- `KEYSTORE_PASS`: رمز Keystore
- `KEY_ALIAS`: مقدار `lumen` (اختیاری؛ مقدار پیش‌فرض همین است)
- `KEY_PASSWORD`: رمز کلید (اختیاری؛ اگر جداگانه تنظیم نشود، همان `KEYSTORE_PASS` استفاده می‌شود)

Workflow ابتدا APK آزمایشی Debug را می‌سازد. اگر Keystore معتبر و Secrets تنظیم شده باشند، APK امضاشده Release را نیز می‌سازد. اگر کلید معتبر نباشد، Release را رد می‌کند تا کل اجرای CI به‌خاطر کلید خراب Fail نشود.

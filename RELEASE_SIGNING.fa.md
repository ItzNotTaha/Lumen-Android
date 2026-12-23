# راه‌اندازی امضای امن نسخه Release لومن

Workflow جدید همیشه APK آزمایشی Debug را می‌سازد. نسخه Release فقط وقتی ساخته می‌شود که Keystore معتبر در GitHub Secrets تنظیم شده باشد.

## هشدار مهم درباره آپدیت

اگر Lumen قبلاً در مایکت یا فروشگاه دیگری منتشر شده، باید **همان کلید امضای نسخه قبلی** را استفاده کنی. با ساخت کلید جدید ممکن است امکان نصب آپدیت روی نسخه قبلی از بین برود. اگر کلید قبلی را نداری، قبل از انتشار نسخه جدید با پشتیبانی فروشگاه هماهنگ کن.

## اگر این اولین انتشار است

روی ویندوز، در پوشه‌ای خصوصی و خارج از مخزن GitHub، یک کلید بساز. لازم است Java JDK نصب باشد تا دستور `keytool` در دسترس باشد:

```powershell
keytool -genkeypair -v -keystore release.p12 -storetype PKCS12 -alias lumen -keyalg RSA -keysize 3072 -validity 10000
```

برای این تنظیم پروژه، از **یک رمز یکسان** برای Keystore و کلید `lumen` استفاده کن. فایل `release.p12` را در مخزن GitHub آپلود نکن و برای کسی نفرست. از آن دو نسخه پشتیبان امن و آفلاین نگه دار.

## افزودن GitHub Secrets

در PowerShell، از همان پوشه‌ای که `release.p12` در آن قرار دارد، Base64 تک‌خطی بساز و در Clipboard کپی کن:

```powershell
$b64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\release.p12)))
Set-Clipboard -Value $b64
```

در GitHub به مسیر زیر برو:

`Repository → Settings → Secrets and variables → Actions → New repository secret`

دو Secret با این نام‌ها بساز:

- `KEYSTORE_B64`: مقدار Base64 کپی‌شده
- `KEYSTORE_PASS`: همان رمز Keystore

پس از افزودن Secrets، از تب Actions، Workflow با نام `Lumen Android APK` را با شاخه `main` اجرا کن.

## خروجی‌ها

- `lumen-debug-apk`: نسخه آزمایشی برای نصب و بررسی
- `lumen-release-apk`: نسخه Release امضاشده، فقط در صورت تنظیم و اعتبار Keystore

اگر Secrets تنظیم نشده باشند، Workflow با موفقیت APK آزمایشی را می‌سازد و مرحله Release را با پیام اطلاع‌رسانی رد می‌کند.
اگر Keystore اشتباه باشد، مرحله اعتبارسنجی پیام خطای مشخص می‌دهد و Release ساخته نمی‌شود.

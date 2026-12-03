<div align="center">

<img src="docs/icon.png" width="96" alt="">

# Mahfazti | محفظتي

Mahfazti is a light, simple app that shows you where your money goes.

<div dir="rtl">محفظتي تطبيق خفيف وبسيط بيساعدك تعرف قروشك بتمشي وين.</div>

[![Download](https://img.shields.io/badge/Download-Android-3ddc84?style=for-the-badge)](https://github.com/abochaomer/mahfazti/releases/latest/download/Mahfazti.apk)
[![Details](https://img.shields.io/badge/App_page-omer--osman.web.app-1d2433?style=for-the-badge)](https://omer-osman.web.app/#app=mahfazti)

![Version](https://img.shields.io/badge/version-1.0.0-blue) ![License](https://img.shields.io/badge/license-MIT-green) ![Ads](https://img.shields.io/badge/ads-none-brightgreen) ![Size](https://img.shields.io/badge/size-0.2_MB-lightgrey)

</div>

## Screenshots

<img src="docs/screenshots/en-1.webp" width="200" alt="">
<img src="docs/screenshots/en-2.webp" width="200" alt="">
<img src="docs/screenshots/en-3.webp" width="200" alt="">
<img src="docs/screenshots/en-4.webp" width="200" alt="">
<img src="docs/screenshots/en-5.webp" width="200" alt="">

<div dir="rtl">

## صور من التطبيق

</div>

<img src="docs/screenshots/ar-1.webp" width="200" alt="">
<img src="docs/screenshots/ar-2.webp" width="200" alt="">
<img src="docs/screenshots/ar-3.webp" width="200" alt="">
<img src="docs/screenshots/ar-4.webp" width="200" alt="">
<img src="docs/screenshots/ar-5.webp" width="200" alt="">

---

<div dir="rtl">

## عن التطبيق

محفظتي تطبيق خفيف وبسيط بيساعدك تعرف قروشك بتمشي وين. سجّل دخلك ومصروفك في ثواني، والتطبيق بيحسب الرصيد براهو، وبيوريك تقارير واضحة بالرسوم عن كل شهر. كل بياناتك قاعدة في جوالك بس، والتطبيق ما بيطلب حتى صلاحية الإنترنت.

### المميزات

- تسجيل الدخل والمصروف مع الفئة والتاريخ والملاحظة
- الرصيد بيتحسب تلقائياً
- تصفح العمليات بالشهر مع فلترة الدخل والمصروف
- رسم دائري للفئات ورسم أعمدة لآخر ستة شهور
- متوسط الصرف اليومي ونسبة الادخار
- ميزانية شهرية بشريط تقدم بيتلون حسب الصرف
- نسخة احتياطية واسترجاع بملف

### الخصوصية

ما بيجمع أي بيانات، وما بيطلب أي صلاحية، ولا حتى الإنترنت.

### التثبيت

نزّل ملف التثبيت وافتحو في جوالك. لو الجوال طلب السماح بالتثبيت من مصادر غير معروفة، وافق، ده طبيعي لأي تطبيق من خارج المتجر.

**يحتاج:** أندرويد ٧ أو أحدث

</div>

---

## About

Mahfazti is a light, simple app that shows you where your money goes. Log income and expenses in seconds, the balance updates itself, and clear monthly charts tell the story. All your data stays on your phone; the app doesn't even ask for internet access.

### Features

- Log income and expenses with category, date and note
- Automatic running balance
- Browse by month and filter income or expenses
- Category pie chart and a six-month bar chart
- Average daily spend and savings rate
- Monthly budget with a color-coded progress bar
- Backup and restore to a file

### Privacy

Collects no data and asks for no permissions, not even internet.

### Install

Download the APK and open it on your phone. If Android asks to allow installs from unknown sources, allow it; that is normal for apps outside the store.

**Requires:** Android 7 or newer

---

## For developers

تصميم وتطوير: **عمر عثمان**
الإصدار 1.0.0


### التثبيت على الجوال

1. انقل ملف الـ APK للجوال.
2. افتحه واسمح بالتثبيت من هذا المصدر لو طلب منك.

### الرفع على متجر Google Play

المتجر يطلب ملف AAB وليس APK:

1. فك ضغط `Mahfazti-source.zip` وافتح المجلد في Android Studio.
2. ملفا المفتاح موجودان مسبقاً داخل المشروع، والتوقيع يتم تلقائياً.
3. من القائمة Build ثم Generate Signed App Bundle، أو من الطرفية:
   `gradlew bundleRelease`
4. الملف يطلع في `app/build/outputs/bundle/release/app-release.aab`
5. ارفعه في Play Console، وفعّل Play App Signing.

### مطابقة شروط متجر Play

- الاستهداف: Android 16 (API 36)، والحد الأدنى Android 7 (API 24).
- بدون أي صلاحيات (ولا حتى الإنترنت).
- كل البيانات محلية في قاعدة SQLite داخل الجوال.
- النسخ الاحتياطي عبر منتقي الملفات الرسمي، بدون صلاحية تخزين.
- يدعم العرض من الحافة للحافة وزر الرجوع التنبؤي في أندرويد 15 و16.
- بدون مكتبات خارجية أو إعلانات أو تتبع.

#### نموذج أمان البيانات (Data safety) في Play Console

- هل يجمع التطبيق بيانات؟ **لا**
- هل يشارك بيانات مع جهات أخرى؟ **لا**

#### سياسة الخصوصية

المتجر يطلب رابطاً عاماً. ارفع `privacy-policy.html` على أي استضافة مجانية (مثل GitHub Pages) وضع الرابط في Play Console.

### مميزات التطبيق

- إضافة الدخل والمصروف مع الفئة والتاريخ والملاحظة، والرصيد يُحسب تلقائياً.
- تصفح العمليات حسب الشهر مع فلترة الدخل والمصروف.
- تقارير برسم دائري للفئات ورسم أعمدة لآخر 6 أشهر، ومتوسط الصرف اليومي ونسبة الادخار.
- ميزانية شهرية مع شريط تقدم يتلون حسب الاستهلاك.
- الإعدادات: الوضع الفاتح أو الداكن، 7 ألوان للتطبيق، العربية أو الإنجليزية، 12 عملة، الكسور العشرية، شكل الأرقام، النوع الافتراضي للعملية، تأكيد الحذف.
- الخصوصية: قفل برمز من 4 أرقام، إخفاء المبالغ، منع لقطات الشاشة.
- البيانات: إدارة الفئات (إيموجي ولون)، تصدير واستعادة نسخة احتياطية، تصدير لإكسل، حذف الكل.
- شاشة "عن التطبيق" فيها اسم المصمم والخصوصية.

---

<div align="center">

Made by **Omer Osman** · [omer-osman.web.app](https://omer-osman.web.app) · MIT License

</div>

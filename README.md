# هلال — تقويم هجري + مواقيت + ويدج زجاجي

## فتح المشروع في Acode
1. فك ضغط `Hilal.zip` بمدير الملفات.
2. في Acode: القائمة ← Open Folder ← Add a folder ← اختر مجلد `Hilal`.
3. الملفات الأساسية: `app/src/main/java/com/rouachedi/hilal/` (كود Kotlin) و `app/src/main/res/` (التصاميم).

## بناء APK
Acode محرّر فقط ولا يبني تطبيقات أندرويد الأصلية، فنستعمل GitHub Actions (مجاني) ليبني لك الـAPK:
1. أنشئ حسابًا في github.com ثم مستودعًا جديدًا (New repository).
2. ارفع كل محتويات المجلد، بما فيها المجلد المخفي `.github`.
3. تبويب Actions ← Build APK ← Run workflow (يشتغل تلقائيًا عند كل رفع).
4. بعد 5 إلى 8 دقائق افتح التشغيل الأخير ← Artifacts ← `Hilal-APK` ← نزّل وفكّ الضغط ← `app-debug.apk`.
5. ثبّته على الهاتف (اسمح بالتثبيت من مصدر غير معروف).

## الويدج
اضغط مطوّلًا على الشاشة الرئيسية ← Widgets ← «هلال».

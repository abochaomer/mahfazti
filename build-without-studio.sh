#!/bin/bash
set -e
P=/home/claude/Mahfazti/app/src/main
B=/home/claude/build
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
VC=1; VN=1.0.0
rm -rf $B && mkdir -p $B/gen $B/obj $B/dex
sed 's#<manifest xmlns:android="http://schemas.android.com/apk/res/android">#<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.omerosman.mahfazti">#' $P/AndroidManifest.xml > $B/AndroidManifest.xml
# raw/keep.xml uses tools: namespace only for gradle shrinker; skip it here
mkdir -p $B/res && cp -r $P/res/. $B/res/ && rm -rf $B/res/raw
aapt package -f -m -J $B/gen -M $B/AndroidManifest.xml -S $B/res -A $P/assets -I $JAR \
  --min-sdk-version 24 --target-sdk-version 36 --version-code $VC --version-name $VN \
  -F $B/app.ap_ 2>&1 | grep -v "^$" || true
test -f $B/app.ap_
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath $JAR -d $B/obj \
  $(find $B/gen -name '*.java') $(find $P/java -name '*.java') 2>&1 | grep -v "warning" || true
dalvik-exchange --dex --min-sdk-version=24 --output=$B/dex/classes.dex $B/obj
cp $B/app.ap_ $B/app.unaligned.apk
(cd $B/dex && zip -q -j ../app.unaligned.apk classes.dex)
zipalign -f -p 4 $B/app.unaligned.apk $B/app.aligned.apk
source /home/claude/keys/keystore.properties
apksigner sign --ks /home/claude/keys/$storeFile --ks-key-alias $keyAlias --ks-pass pass:$storePassword --key-pass pass:$keyPassword \
  --min-sdk-version 24 --out $B/Mahfazti-v$VN.apk $B/app.aligned.apk
apksigner verify -v $B/Mahfazti-v$VN.apk | head -5
ls -la $B/*.apk

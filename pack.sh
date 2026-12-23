#!/data/data/com.termux/files/usr/bin/sh
cd /sdcard || exit 1
rm -f /sdcard/carrot3xp.tar /sdcard/carrot3xp.tar.gz
tar -cf /sdcard/carrot3xp.tar carrot3xp && gzip -f /sdcard/carrot3xp.tar
ls -l /sdcard/carrot3xp.tar.gz
echo PACK_DONE
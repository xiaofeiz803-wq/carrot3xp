#!/system/bin/sh
# 把 carrot3xp 源码打包上传到免注册文件站
cd /sdcard/carrot3xp || exit 1
tar -cf /data/local/tmp/c3.tar -C /sdcard carrot3xp
gzip -f /data/local/tmp/c3.tar
ls -l /data/local/tmp/c3.tar.gz
echo "--- uploading ---"
R=$(/system/bin/curl -s -F "reqtype=fileupload" -F "fileToUpload=@/data/local/tmp/c3.tar.gz" https://catbox.moe/user/api.php 2>&1)
echo "CATBOX_RC=$?"
echo "CATBOX_URL=$R"
echo UP_DONE
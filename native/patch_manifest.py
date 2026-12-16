p = 'android/app/src/main/AndroidManifest.xml'
s = open(p).read()
perm = '''    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE"/>
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
'''
svc = '''        <service android:name=".OverlayService" android:exported="false" android:foregroundServiceType="specialUse">
            <property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" android:value="floating_market_widget"/>
        </service>
'''
assert '</application>' in s and '</manifest>' in s
s = s.replace('</application>', svc + '    </application>', 1)
s = s.replace('</manifest>', perm + '</manifest>', 1)
open(p, 'w').write(s)
print('manifest patched')

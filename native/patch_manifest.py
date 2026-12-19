p = 'android/app/src/main/AndroidManifest.xml'
s = open(p).read()
perm = '''    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE"/>
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/>
'''
comp = '''        <service android:name=".OverlayService" android:exported="false" android:foregroundServiceType="specialUse">
            <property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" android:value="floating_market_widget"/>
        </service>
        <service android:name=".MorningService" android:exported="false" android:foregroundServiceType="specialUse">
            <property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" android:value="morning_market_call"/>
        </service>
        <receiver android:name=".MorningReceiver" android:exported="false">
            <intent-filter>
                <action android:name="com.mrstock.app.MORNING"/>
                <action android:name="android.intent.action.BOOT_COMPLETED"/>
            </intent-filter>
        </receiver>
'''
assert '</application>' in s and '</manifest>' in s
s = s.replace('</application>', comp + '    </application>', 1)
s = s.replace('</manifest>', perm + '</manifest>', 1)
open(p, 'w').write(s)
print('manifest patched')

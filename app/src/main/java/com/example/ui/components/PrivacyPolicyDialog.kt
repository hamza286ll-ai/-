package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CreamCard
import com.example.ui.theme.EarthBrown
import com.example.ui.theme.EarthBrownDark
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.PalmGreen

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("privacy_policy_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = "سياسة الخصوصية",
                        tint = PalmGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "سياسة الخصوصية",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EarthBrownDeep
                        )
                        Text(
                            text = "سوق المواشي  •  آخر تحديث: ديسمبر 2026",
                            style = MaterialTheme.typography.labelMedium,
                            color = EarthBrown
                        )
                    }
                }

                HorizontalDivider(color = EarthBrown.copy(alpha = 0.18f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PolicySection(
                        title = "1. حفظ البيانات محلياً",
                        body = "يتم حفظ جميع بيانات اللعبة (رصيد القروش، المواشي، المدن المفتوحة، إعدادات الصوت، وتقدم المكافآت) محلياً على جهازك فقط. لا نقوم بإنشاء حسابات أو رفع بياناتك الشخصية إلى أي خادم خارجي."
                    )
                    PolicySection(
                        title = "2. الأذونات المستخدمة",
                        body = "لا يطلب التطبيق أذونات حساسة مثل الموقع أو الكاميرا أو الميكروفون أو جهات الاتصال أو ملفات الصور. نستخدم فقط إذن التحقق من حالة الشبكة (ACCESS_NETWORK_STATE) للتأكد من توفر اتصال بالإنترنت قبل عرض خيارات إعلانات المكافآت."
                    )
                    PolicySection(
                        title = "3. الإعلانات والمحتوى الخارجي",
                        body = "تعمل هذه النسخة بنظام مكافآت محلي تجريبي ولا تعرض إعلانات طرف ثالث حالياً. في حال إضافة خدمات إعلانية مثل Google AdMob في تحديثات مستقبلية، سيتم تحديث هذه السياسة لتوضيح بيانات الإعلان المعالجة."
                    )
                    PolicySection(
                        title = "4. خصوصية الأطفال وحذف البيانات",
                        body = "اللعبة مناسبة لجميع الأعمار ولا تجمع معلومات شخصية عن الأطفال. يمكنك حذف كل بيانات اللعبة في أي وقت عن طريق مسح بيانات التطبيق من إعدادات الجهاز أو إلغاء تثبيت التطبيق."
                    )
                    PolicySection(
                        title = "5. التواصل",
                        body = "لأي استفسار حول الخصوصية، يمكنك التواصل مع مطور التطبيق عبر بيانات الدعم المعروضة في صفحة التطبيق على متجر Google Play."
                    )
                }

                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_close_privacy_policy"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PalmGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "فهمت، إغلاق",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PolicySection(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = EarthBrownDeep
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
            color = EarthBrownDark
        )
    }
}

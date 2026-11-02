package __PACKAGE__

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.monkeys.flowledger.ElasticSegmentBar
import com.monkeys.flowledger.LedgerListReflow
import com.monkeys.flowledger.LedgerSwipeRow

/** Independent showcase exercising the original extracted-beta FMV UI code.
 * No app payments, user data, notifications, or network permissions.
 */
class MainActivity : Activity() {
    private data class Row(val id: Long, val name: String, val details: String)
    private val records = mutableListOf(
        Row(1001, "橡胶阻力左滑", "左滑试试双档阻力与触觉反馈"),
        Row(1002, "卡片斜向飞出", "继续左滑到删除档位再松手"),
        Row(1003, "FLIP 列表补位", "删除成功后其余卡片平滑补位"),
        Row(1004, "连续动效身份", "下方底部导航采用真实 FMV 源码")
    )
    private fun dp(n: Int) = (n * resources.displayMetrics.density + 0.5f).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(38), dp(22), dp(20))
            setBackgroundColor(Color.parseColor("#F6F4F0"))
        }
        fun heading(value: String, size: Float, dark: Boolean) = TextView(this).apply {
            text = value; textSize = size
            setTextColor(Color.parseColor(if (dark) "#17191C" else "#73797E"))
            typeface = if (dark) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        root.addView(heading("APP FACTORY / PREVIEW 01", 12f, false))
        root.addView(heading("流体动效实验室", 29f, true).apply {
            setPadding(0, dp(12), 0, dp(5))
        })
        val subtitle = heading("四个 FMV 原生动效 · 真源码复用", 14f, false)
        root.addView(subtitle)
        val list = ListView(this).apply {
            divider = null; clipToPadding = false
            setPadding(0, dp(20), 0, dp(12))
            overScrollMode = ListView.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        lateinit var adapter: BaseAdapter
        adapter = object : BaseAdapter() {
            override fun getCount() = records.size
            override fun getItem(position: Int) = records[position]
            override fun getItemId(position: Int) = records[position].id
            override fun hasStableIds() = true
            override fun getView(position: Int, convertView: android.view.View?, parent: ViewGroup): android.view.View {
                val item = records[position]
                val row = LedgerSwipeRow(this@MainActivity)
                val contents = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(heading(item.name, 17f, true))
                    addView(heading(item.details, 12f, false).apply { setPadding(0, dp(7), 0, 0) })
                }
                row.surface.addView(contents, LinearLayout.LayoutParams(-1, -2))
                row.onEdit = { Toast.makeText(this@MainActivity, "编辑回调 · ${item.name}", Toast.LENGTH_SHORT).show() }
                row.onOpen = { Toast.makeText(this@MainActivity, item.name, Toast.LENGTH_SHORT).show() }
                row.onDelete = {
                    LedgerListReflow.removeAndAnimate(list) {
                        val removed = records.removeAll { it.id == item.id }
                        if (removed) adapter.notifyDataSetChanged()
                        removed
                    }
                }
                return LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, dp(5), 0, dp(8))
                    addView(row, LinearLayout.LayoutParams(-1, -2))
                }
            }
        }
        list.adapter = adapter
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = ElasticSegmentBar(this, listOf("首页", "动效", "构建")) { index ->
            subtitle.text = when (index) {
                0 -> "四个 FMV 原生动效 · 真源码复用"
                1 -> "420ms Tab · 橡胶滑动 · 飞出 · 补位"
                else -> "GitHub Actions · Android Debug APK 预览"
            }
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(60)).apply { topMargin = dp(12) })
        root.addView(heading("演示版 · 无数据上传 · Debug 签名非长期升级证书", 11f, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, 0)
        })
        setContentView(root)
    }
}

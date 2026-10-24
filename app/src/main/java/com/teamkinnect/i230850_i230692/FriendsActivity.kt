package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.inSpans

/**
 * 14 · Friends – the Friends tab, opened from the tab bar on Home.
 *  - Confirm / Delete answer a request; the row says what happened and the request count drops
 *  - Tapping a request's avatar or name opens their profile
 *  - Suggestions / Your friends chips toggle; tabs and search work as on Home (TabBar.kt)
 */
class FriendsActivity : AppCompatActivity() {

    private class Request(
        @param:StringRes val initials: Int,
        @param:ColorRes val color: Int,
        @param:StringRes val name: Int,
        @param:StringRes val time: Int,
        val mutual: Int
    )

    private val requests = listOf(
        Request(R.string.request_si_initials, R.color.avatar_si, R.string.request_si_name, R.string.request_si_time, 8),
        Request(R.string.request_ba_initials, R.color.avatar_lm, R.string.request_ba_name, R.string.request_ba_time, 14),
        Request(R.string.request_nf_initials, R.color.avatar_of, R.string.request_nf_name, R.string.request_nf_time, 3),
        Request(R.string.request_ds_initials, R.color.avatar_ds, R.string.request_ds_name, R.string.request_ds_time, 21)
    )

    /** Answer per request index: true = confirmed, false = deleted. */
    private val answers = mutableMapOf<Int, Boolean>()

    private lateinit var tvRequestsTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_friends)

        tvRequestsTitle = findViewById(R.id.tvRequestsTitle)

        savedInstanceState?.let { state ->
            state.getIntArray(STATE_CONFIRMED)?.forEach { answers[it] = true }
            state.getIntArray(STATE_DELETED)?.forEach { answers[it] = false }
        }

        setUpTabs(Tab.FRIENDS)

        val filters = findViewById<LinearLayout>(R.id.friendFilters)
        for (i in 0 until filters.childCount) {
            val chip = filters.getChildAt(i)
            chip.setOnClickListener {
                val select = !chip.isSelected
                for (j in 0 until filters.childCount) filters.getChildAt(j).isSelected = false
                chip.isSelected = select
            }
        }

        val list = findViewById<LinearLayout>(R.id.requestList)
        requests.forEachIndexed { index, request -> addRequestRow(list, index, request) }
        showRequestCount()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(STATE_CONFIRMED, answers.filterValues { it }.keys.toIntArray())
        outState.putIntArray(STATE_DELETED, answers.filterValues { !it }.keys.toIntArray())
    }

    private fun addRequestRow(parent: LinearLayout, index: Int, request: Request) {
        val row = layoutInflater.inflate(R.layout.item_friend_request, parent, false)
        row.findViewById<TextView>(R.id.tvAvatar).apply {
            setText(request.initials)
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, request.color))
        }
        row.findViewById<TextView>(R.id.tvName).setText(request.name)
        row.findViewById<TextView>(R.id.tvTime).setText(request.time)
        row.findViewById<TextView>(R.id.tvMutual).text =
            resources.getQuantityString(R.plurals.mutual_friends, request.mutual, request.mutual)

        // Avatar or name opens their profile
        val openProfile = View.OnClickListener {
            startActivity(
                Intent(this, OtherProfileActivity::class.java)
                    .putExtra(OtherProfileActivity.EXTRA_NAME, getString(request.name))
                    .putExtra(OtherProfileActivity.EXTRA_INITIALS, getString(request.initials))
                    .putExtra(OtherProfileActivity.EXTRA_COLOR, request.color)
                    .putExtra(OtherProfileActivity.EXTRA_MUTUAL, request.mutual)
            )
        }
        row.findViewById<View>(R.id.tvAvatar).setOnClickListener(openProfile)
        row.findViewById<View>(R.id.tvName).setOnClickListener(openProfile)

        row.findViewById<View>(R.id.btnConfirm).setOnClickListener { answer(row, index, true) }
        row.findViewById<View>(R.id.btnDelete).setOnClickListener { answer(row, index, false) }
        answers[index]?.let { showAnswer(row, it) }
        parent.addView(row)
    }

    private fun answer(row: View, index: Int, confirmed: Boolean) {
        answers[index] = confirmed
        showAnswer(row, confirmed)
        showRequestCount()
    }

    private fun showAnswer(row: View, confirmed: Boolean) {
        row.findViewById<View>(R.id.actions).visibility = View.GONE
        row.findViewById<TextView>(R.id.tvStatus).apply {
            visibility = View.VISIBLE
            setText(if (confirmed) R.string.request_accepted else R.string.request_removed)
        }
    }

    /** "Friend requests" followed by the pending count in rust. */
    private fun showRequestCount() {
        val pending = TOTAL_REQUESTS - answers.size
        val rust = ContextCompat.getColor(this, R.color.accent_rust)
        tvRequestsTitle.text = SpannableStringBuilder(getString(R.string.friend_requests))
            .append(' ')
            .inSpans(ForegroundColorSpan(rust)) { append(pending.toString()) }
    }

    private companion object {
        /** Requests waiting in total; only the newest four are listed. */
        const val TOTAL_REQUESTS = 12
        const val STATE_CONFIRMED = "confirmed"
        const val STATE_DELETED = "deleted"
    }
}

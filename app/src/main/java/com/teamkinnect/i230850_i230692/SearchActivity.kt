package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.core.widget.doAfterTextChanged

/**
 * 13 · Search – opened from the search button on Home.
 *  - Results update as you type: people and groups whose name contains the query
 *  - Filter chips narrow the results (All, People, Groups; Posts and Marketplace have none)
 *  - Add-friend sends a request (tap again to cancel), Join toggles membership
 *  - Tapping a recent search runs it again, X removes it; searching adds the query to the top
 *  - Tapping a person opens their profile
 */
class SearchActivity : AppCompatActivity() {

    private class Person(
        @param:StringRes val initials: Int,
        @param:ColorRes val color: Int,
        @param:StringRes val name: Int,
        @param:StringRes val subtitle: Int,
        val isFriend: Boolean,
        val mutual: Int
    )

    private val people = listOf(
        Person(R.string.story_of_initials, R.color.avatar_of, R.string.story_of_name, R.string.person_of_subtitle, true, 38),
        Person(R.string.person_os_initials, R.color.avatar_si, R.string.person_os_name, R.string.person_os_subtitle, false, 12),
        Person(R.string.person_ot_initials, R.color.avatar_ha, R.string.person_ot_name, R.string.person_ot_subtitle, false, 3)
    )

    private lateinit var etSearch: EditText
    private lateinit var filters: LinearLayout
    private lateinit var peopleRows: List<View>
    private lateinit var recentList: LinearLayout
    private lateinit var btnJoin: TextView

    private var filter = FILTER_ALL
    private var joined = false
    private val requested = mutableSetOf<Int>()
    private val recents = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        etSearch = findViewById(R.id.etSearch)
        filters = findViewById(R.id.filters)
        recentList = findViewById(R.id.recentList)
        btnJoin = findViewById(R.id.btnJoin)

        if (savedInstanceState != null) {
            filter = savedInstanceState.getInt(STATE_FILTER)
            joined = savedInstanceState.getBoolean(STATE_JOINED)
            savedInstanceState.getIntArray(STATE_REQUESTED)?.let { requested.addAll(it.toList()) }
            savedInstanceState.getStringArrayList(STATE_RECENTS)?.let { recents.addAll(it) }
        } else {
            recents.addAll(
                listOf(R.string.recent_lina, R.string.recent_study_desk, R.string.recent_smd_class).map(::getString)
            )
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnClear).setOnClickListener {
            etSearch.text = null
            etSearch.requestFocus()
            getSystemService(InputMethodManager::class.java)?.showSoftInput(etSearch, 0)
        }
        etSearch.doAfterTextChanged { refresh() }
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch()
                true
            } else {
                false
            }
        }

        for (i in 0 until filters.childCount) {
            filters.getChildAt(i).setOnClickListener {
                filter = i
                refresh()
            }
        }
        findViewById<View>(R.id.btnSeeAllPeople).setOnClickListener {
            filter = FILTER_PEOPLE
            refresh()
        }

        val peopleList = findViewById<LinearLayout>(R.id.peopleList)
        peopleRows = people.mapIndexed { index, person -> addPersonRow(peopleList, index, person) }

        btnJoin.setOnClickListener {
            joined = !joined
            showJoined()
        }
        showJoined()

        showRecents()
        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_FILTER, filter)
        outState.putBoolean(STATE_JOINED, joined)
        outState.putIntArray(STATE_REQUESTED, requested.toIntArray())
        outState.putStringArrayList(STATE_RECENTS, ArrayList(recents))
    }

    private fun addPersonRow(parent: LinearLayout, index: Int, person: Person): View {
        val row = layoutInflater.inflate(R.layout.item_search_person, parent, false)
        row.findViewById<TextView>(R.id.tvAvatar).apply {
            setText(person.initials)
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, person.color))
        }
        row.findViewById<TextView>(R.id.tvName).setText(person.name)
        row.findViewById<TextView>(R.id.tvSubtitle).setText(person.subtitle)

        row.setOnClickListener {
            startActivity(
                Intent(this, OtherProfileActivity::class.java)
                    .putExtra(OtherProfileActivity.EXTRA_NAME, getString(person.name))
                    .putExtra(OtherProfileActivity.EXTRA_INITIALS, getString(person.initials))
                    .putExtra(OtherProfileActivity.EXTRA_COLOR, person.color)
                    .putExtra(OtherProfileActivity.EXTRA_MUTUAL, person.mutual)
            )
        }

        if (!person.isFriend) {
            val button = row.findViewById<ImageView>(R.id.btnAddFriend)
            button.visibility = View.VISIBLE
            button.setOnClickListener {
                if (!requested.remove(index)) requested.add(index)
                showRequest(button, index, person)
            }
            showRequest(button, index, person)
        }
        parent.addView(row)
        return row
    }

    /** Teal-on-mint add icon before a request, white check on teal once it is sent. */
    private fun showRequest(button: ImageView, index: Int, person: Person) {
        val sent = index in requested
        button.setImageResource(if (sent) R.drawable.ic_person_check else R.drawable.ic_person_add)
        button.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, if (sent) R.color.primary_teal else R.color.chip_selected_bg)
        )
        ImageViewCompat.setImageTintList(
            button, ColorStateList.valueOf(ContextCompat.getColor(this, if (sent) R.color.white else R.color.primary_teal))
        )
        val name = getString(person.name)
        button.contentDescription = getString(if (sent) R.string.cd_request_sent else R.string.cd_add_friend, name)
    }

    private fun showJoined() {
        btnJoin.setText(if (joined) R.string.joined else R.string.join)
        btnJoin.setBackgroundResource(if (joined) R.drawable.bg_muted_button else R.drawable.bg_teal_button)
        btnJoin.setTextColor(ContextCompat.getColor(this, if (joined) R.color.text_primary else R.color.white))
    }

    /** Shows the sections and rows that match the query and the selected filter. */
    private fun refresh() {
        val query = etSearch.text.toString().trim()
        val hasQuery = query.isNotEmpty()

        for (i in 0 until filters.childCount) filters.getChildAt(i).isSelected = i == filter
        findViewById<View>(R.id.btnClear).visibility = if (hasQuery) View.VISIBLE else View.GONE

        var anyPerson = false
        people.forEachIndexed { i, person ->
            val match = hasQuery && getString(person.name).contains(query, ignoreCase = true)
            peopleRows[i].visibility = if (match) View.VISIBLE else View.GONE
            anyPerson = anyPerson || match
        }
        val groupMatch = hasQuery && getString(R.string.group_op_name).contains(query, ignoreCase = true)

        val showPeople = anyPerson && (filter == FILTER_ALL || filter == FILTER_PEOPLE)
        val showGroups = groupMatch && (filter == FILTER_ALL || filter == FILTER_GROUPS)
        findViewById<View>(R.id.sectionPeople).visibility = if (showPeople) View.VISIBLE else View.GONE
        findViewById<View>(R.id.sectionGroups).visibility = if (showGroups) View.VISIBLE else View.GONE
        // "See all people" is pointless once only people are shown
        findViewById<View>(R.id.btnSeeAllPeople).visibility = if (filter == FILTER_PEOPLE) View.GONE else View.VISIBLE

        val tvNoResults = findViewById<TextView>(R.id.tvNoResults)
        tvNoResults.visibility = if (hasQuery && !showPeople && !showGroups) View.VISIBLE else View.GONE
        tvNoResults.text = getString(R.string.no_results, query)
    }

    private fun showRecents() {
        recentList.removeAllViews()
        for (query in recents) {
            val row = layoutInflater.inflate(R.layout.item_recent_search, recentList, false)
            row.findViewById<TextView>(R.id.tvQuery).text = query
            row.setOnClickListener {
                etSearch.setText(query)
                etSearch.setSelection(query.length)
            }
            row.findViewById<View>(R.id.btnRemove).apply {
                contentDescription = getString(R.string.cd_remove_recent, query)
                setOnClickListener {
                    recents.remove(query)
                    recentList.removeView(row)
                    updateRecentSection()
                }
            }
            recentList.addView(row)
        }
        updateRecentSection()
    }

    private fun updateRecentSection() {
        findViewById<View>(R.id.sectionRecent).visibility = if (recents.isEmpty()) View.GONE else View.VISIBLE
    }

    /** Keyboard search: hide the keyboard and remember the query at the top of Recent searches. */
    private fun runSearch() {
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(etSearch.windowToken, 0)
        etSearch.clearFocus()
        val query = etSearch.text.toString().trim()
        if (query.isEmpty()) return
        recents.removeAll { it.equals(query, ignoreCase = true) }
        recents.add(0, query)
        showRecents()
    }

    private companion object {
        const val FILTER_ALL = 0
        const val FILTER_PEOPLE = 1
        const val FILTER_GROUPS = 3
        const val STATE_FILTER = "filter"
        const val STATE_JOINED = "joined"
        const val STATE_REQUESTED = "requested"
        const val STATE_RECENTS = "recents"
    }
}

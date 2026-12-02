package com.example.emptyactivity.helpers

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList

// The composables from this file are taken from the AppDev notes, day 12 and 13, slides 9 and 15
// Link: https://johnabbott.sharepoint.com/:p:/r/sites/F25-4205A6AB-00001/_layouts/15/Doc2.aspx?action=edit&sourcedoc=%7Bbf03364b-5c83-4d55-ae8d-a72c9448d8a7%7D&wdOrigin=TEAMS-MAGLEV.teamsSdk_ns.rwc&wdExp=TEAMS-TREATMENT&wdhostclicktime=1758922440996&web=1

/* Stateless */
@Composable
fun DisplayGivenList(list: List<Int>) {
    LazyColumn(userScrollEnabled = true) {
        if (list.count() > 0) {
            items(items = list) { item ->
                Text(text = "" + item)
            }
        }
    }
}

@Composable
fun <T: Any> rememberMutableStateListOf(vararg elements: T): SnapshotStateList<T> {
    return rememberSaveable(
        saver = listSaver(
            save = { stateList ->
                if (stateList.isNotEmpty()) {
                    val first = stateList.first()
                    if (!canBeSaved(first)) {
                        throw IllegalStateException("${first::class} cannot be saved. By default only types which can be stored in the Bundle class can be saved.")
                    }
                }
                stateList.toList()
            },
            restore = { it.toMutableStateList() }
        )
    ) {
        elements.toList().toMutableStateList()
    }
}
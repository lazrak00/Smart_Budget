package com.example.smartbudget.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.smartbudget.ui.ecrans.StatsScreen
import com.example.smartbudget.ui.theme.SmartBudgetTheme
import com.example.smartbudget.viewmodel.StatsViewModel

class StatsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val vm = ViewModelProvider(this)[StatsViewModel::class.java]

        return ComposeView(requireContext()).apply {
            setContent {
                SmartBudgetTheme {
                    StatsScreen(vm)
                }
            }
        }
    }
}

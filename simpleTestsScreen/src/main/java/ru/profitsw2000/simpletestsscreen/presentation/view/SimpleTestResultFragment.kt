package ru.profitsw2000.simpletestsscreen.presentation.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import org.koin.android.ext.android.inject
import org.koin.androidx.navigation.koinNavGraphViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import ru.profitsw2000.navigator.Navigator
import ru.profitsw2000.simpletestsscreen.R
import ru.profitsw2000.simpletestsscreen.databinding.FragmentSimpleTestResultBinding
import ru.profitsw2000.simpletestsscreen.presentation.viewmodel.SimpleTestViewModel

class SimpleTestResultFragment : Fragment() {

    private var _binding: FragmentSimpleTestResultBinding? = null
    private val binding
        get() = _binding!!
    private val simpleTestViewModel: SimpleTestViewModel by viewModel()
    private val navigator: Navigator by inject()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentSimpleTestResultBinding.bind(inflater.inflate(R.layout.fragment_simple_test_result, container, false))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

    }

}

/**
 * var isExpanded = false
 *
 * headerLayout.setOnClickListener {
 *     isExpanded = !isExpanded
 *
 *     // 1. Плавный поворот иконки на 180 градусов
 *     ivArrow.animate()
 *         .rotation(if (isExpanded) 180f else 0f)
 *         .setDuration(250)
 *         .start()
 *
 *     // 2. Показ или скрытие блока с информацией
 *     contentLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE
 * }
 *
 */
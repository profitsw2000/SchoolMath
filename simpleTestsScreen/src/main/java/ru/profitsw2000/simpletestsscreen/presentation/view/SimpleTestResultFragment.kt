package ru.profitsw2000.simpletestsscreen.presentation.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ru.profitsw2000.simpletestsscreen.R

class SimpleTestResultFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_simple_test_result, container, false)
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
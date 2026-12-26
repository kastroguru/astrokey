package eu.kastroguru.astrodiary.ui.onboarding

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.AppLanguage
import eu.kastroguru.astrodiary.data.AppText
import eu.kastroguru.astrodiary.data.ChosenLanguage
import eu.kastroguru.astrodiary.databinding.FragmentLanguagePickerBinding

class LanguagePickerFragment : Fragment() {

    private var _binding: FragmentLanguagePickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLanguagePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        for (language in AppLanguage.inOrder(AppText.language)) {
            val row = MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
            row.text = language.ownName
            row.isAllCaps = false
            row.textSize = 17f
            row.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            row.strokeColor = ContextCompat.getColorStateList(requireContext(), R.color.gold)
            row.setOnClickListener { pickLanguage(language) }
            binding.languageList.addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun pickLanguage(language: AppLanguage) {
        requireContext()
            .getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("language_picked", true)
            .apply()

        val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (currentTag.startsWith(language.tag)) {
            // Locale unchanged — no activity recreate will happen, navigate manually.
            findNavController().navigate(R.id.action_languagePickerFragment_to_readingModePickerFragment)
        } else {
            // Locale changed — activity recreates; MainActivity routes to the next screen.
            ChosenLanguage.choose(requireContext(), language)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

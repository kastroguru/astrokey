package eu.kastroguru.astrodiary.ui.settings

import android.app.Dialog
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.databinding.DialogAstrocomImportBinding
import eu.kastroguru.astrodiary.ui.settings.AstroComImportViewModel.State
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AstroComImportDialog : DialogFragment() {

    private val viewModel: AstroComImportViewModel by viewModels()
    private lateinit var binding: DialogAstrocomImportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Started means shown, and the buttons exist only in a dialog that is shown
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.state.collect(::render) } }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogAstrocomImportBinding.inflate(layoutInflater)
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.import_astrocom_title)
            .setView(binding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.import_btn, null)
            .create()
    }

    private fun render(state: State) {
        val asking = state is State.Asking
        val working = state is State.Working
        isCancelable = !working
        binding.tvInstructions.visibility = if (asking) View.VISIBLE else View.GONE
        binding.etAafData.visibility = if (asking) View.VISIBLE else View.GONE
        binding.layoutProgress.visibility = if (asking) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (working) View.VISIBLE else View.GONE
        when (state) {
            is State.Working -> binding.tvProgress.text = getString(R.string.import_progress, state.record, state.of)
            is State.Done -> binding.tvProgress.text = listOfNotNull(
                getString(R.string.import_added, state.added),
                state.skipped.takeIf { it > 0 }?.let { getString(R.string.import_skipped, it) },
                state.refused.takeIf { it.isNotEmpty() }?.let { getString(R.string.import_refused, it.size, it.joinToString(limit = 12)) },
            ).joinToString("\n\n")
            is State.Asking -> Unit
        }

        val dialog = dialog as AlertDialog
        val import = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val close = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
        import.isEnabled = !working
        close.isEnabled = !working
        close.visibility = if (state is State.Done) View.GONE else View.VISIBLE
        import.setText(if (state is State.Done) R.string.ok else R.string.import_btn)
        import.setOnClickListener {
            if (state is State.Done) dismiss()
            else if (!viewModel.import(binding.etAafData.text.toString())) binding.etAafData.run {
                requestFocus() // the words of an error are shown only in the field that has the focus
                error = getString(R.string.import_no_data)
            }
        }
    }
}

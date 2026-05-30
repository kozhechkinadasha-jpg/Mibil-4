package com.example.kozhechkinadariaandreevna

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.kozhechkinadariaandreevna.databinding.FragmentMainContentBinding
import java.util.Calendar

class MainContentFragment : Fragment() {

    private var _binding: FragmentMainContentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainContentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonStartService.setOnClickListener {
            requireContext().startService(
                Intent(requireContext(), CounterService::class.java)
            )
        }
        binding.buttonDatePicker.setOnClickListener { showDatePicker() }
        binding.buttonTimePicker.setOnClickListener { showTimePicker() }
        binding.buttonAlert.setOnClickListener { showAlertDialog() }
        binding.buttonCustomDialog.setOnClickListener { showCustomDialog() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                binding.editDate.setText(String.format("%02d.%02d.%04d", d, m + 1, y))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, h, min ->
                binding.editTime.setText(String.format("%02d:%02d", h, min))
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun showAlertDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.alert_title)
            .setMessage(R.string.alert_message)
            .setPositiveButton(R.string.go_second_activity) { _, _ ->
                startActivity(Intent(requireContext(), SecondActivity::class.java))
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showCustomDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.custom_dialog)
        val edit = dialog.findViewById<EditText>(R.id.editCustom)
        dialog.findViewById<Button>(R.id.buttonOk).setOnClickListener {
            binding.editCustomResult.setText(edit.text?.toString().orEmpty())
            dialog.dismiss()
        }
        dialog.findViewById<Button>(R.id.buttonOtherFragment).setOnClickListener {
            (activity as? FragmentHost)?.openInfoFragment()
            dialog.dismiss()
        }
        dialog.findViewById<Button>(R.id.buttonCancel).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}

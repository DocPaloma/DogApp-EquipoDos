package com.example.dogapp.view.detail

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.dogapp.R
import com.example.dogapp.data.model.Appointment
import com.example.dogapp.databinding.FragmentDetailAppointmentBinding
import com.example.dogapp.viewmodel.DetailAppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailAppointmentFragment : Fragment() {

    private var _binding: FragmentDetailAppointmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailAppointmentViewModel by viewModels()

    private var appointment: Appointment? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        appointment = extractAppointmentFromArgs()
        appointment?.let { showAppointment(it) }

        val appointmentId = arguments?.getString("appointmentId").orEmpty()
            .ifBlank { appointment?.id.orEmpty() }
        if (appointmentId.isNotBlank()) {
            viewModel.loadAppointment(appointmentId)
        }

        controladores()
        observadorViewModel()
    }

    private fun showAppointment(cita: Appointment) {
        appointment = cita
        binding.tvTitleDetalle.text = cita.petName
        binding.tvTurnNumber.text = "#${cita.turnNumber}"
        binding.tvPetBreed.text = cita.breed
        binding.tvSymptoms.text = cita.symptom
        binding.tvOwnerName.text = "Propietario: ${cita.ownerName}"
        binding.tvOwnerPhone.text = "Teléfono: ${cita.phone}"
        binding.ivPetPhoto.load(cita.imageUrl.ifBlank { null }) {
            placeholder(R.drawable.ic_dog_head)
            error(R.drawable.ic_dog_head)
        }
    }

    private fun controladores() {
        binding.btnReturnDetail.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.fabDeleteAppointment.setOnClickListener {
            appointment?.let { viewModel.deleteAppointment(it.id) }
        }

        binding.fabEditAppointment.setOnClickListener {
            val current = appointment ?: return@setOnClickListener
            val bundle = Bundle().apply {
                putString("appointmentId", current.id)
                putSerializable("appointmentFirestore", current)
                putSerializable("appointment", current.toLegacyEntity())
            }
            findNavController().navigate(
                R.id.action_detailAppointmentFragment_to_editAppointmentFragment,
                bundle
            )
        }
    }

    private fun observadorViewModel() {
        viewModel.appointment.observe(viewLifecycleOwner) { cita ->
            if (cita != null) {
                showAppointment(cita)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBarDetail.isVisible = loading
            binding.fabDeleteAppointment.isEnabled = !loading
            binding.fabEditAppointment.isEnabled = !loading
        }

        viewModel.appointmentDeleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                viewModel.onDeletionHandled()
                findNavController().popBackStack()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                viewModel.onErrorHandled()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractAppointmentFromArgs(): Appointment? {
        val args = arguments ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            args.getSerializable("appointmentFirestore", Appointment::class.java)
        } else {
            args.getSerializable("appointmentFirestore") as? Appointment
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

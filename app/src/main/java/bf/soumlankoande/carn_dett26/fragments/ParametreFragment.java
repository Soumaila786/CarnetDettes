package bf.soumlankoande.carn_dett26.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.utils.*;
import androidx.fragment.app.Fragment;

public class ParametreFragment extends Fragment {

    private Switch switchDarkMode, switchNotifications;
    private TextView txtUserEmail;
    private Button btnLogout, btnAbout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_parametre, container, false);

        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        txtUserEmail = view.findViewById(R.id.txtUserEmail);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnAbout = view.findViewById(R.id.btnAbout);

        // Charger états sauvegardés
        switchDarkMode.setChecked(PreferenceManager.isDarkMode(requireContext()));
        switchNotifications.setChecked(PreferenceManager.isNotificationsEnabled(requireContext()));

        // Email utilisateur
        txtUserEmail.setText("Compte : " + AuthManager.getEmail(requireContext()));

        // Mode sombre
        switchDarkMode.setOnCheckedChangeListener((b, checked) -> {
            PreferenceManager.setDarkMode(requireContext(), checked);
            Toast.makeText(getContext(),
                    checked ? "Mode sombre activé" : "Mode clair activé",
                    Toast.LENGTH_SHORT).show();
        });

        // Notifications
        switchNotifications.setOnCheckedChangeListener((b, checked) -> {
            PreferenceManager.setNotifications(requireContext(), checked);
        });

        // A propos
        btnAbout.setOnClickListener(v -> {
            Toast.makeText(getContext(),
                    "Carnet de dettes v1.0\n© Soumaila",
                    Toast.LENGTH_LONG).show();
        });

        // Déconnexion
        btnLogout.setOnClickListener(v -> {
            AuthManager.logout(requireContext());
            Toast.makeText(getContext(), "Déconnecté", Toast.LENGTH_SHORT).show();
            requireActivity().finish();
        });

        return view;
    }
}
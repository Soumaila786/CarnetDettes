package bf.soumlankoande.carn_dett26.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import bf.soumlankoande.carn_dett26.R;

public class PaiementFragment extends Fragment {

    private RecyclerView rvPaiement;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_paiement, container, false);

        return view;
    }
}

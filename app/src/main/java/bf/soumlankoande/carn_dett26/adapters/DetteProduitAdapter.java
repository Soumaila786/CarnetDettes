package bf.soumlankoande.carn_dett26.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.dette.DetteProduit;

public class DetteProduitAdapter extends RecyclerView.Adapter<DetteProduitAdapter.ViewHolder> {

    private Context context;
    private List<DetteProduit> detteProduits;

    public DetteProduitAdapter(Context context, List<DetteProduit> detteProduits) {
        this.context = context;
        this.detteProduits = detteProduits;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dette_produit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetteProduit dp = detteProduits.get(position);

        // Affichage du nom, prix unitaire et quantité
        holder.tvNom.setText(dp.getProduitName() != null ? dp.getProduitName() : "..." );
        holder.tvPU.setText("PU : "+dp.getPrix_unitaire() + " FCFA");
        holder.tvPTotal.setText("PT: "+dp.getMontant_ligne() + " FCFA");
        holder.tvQte.setText(String.valueOf("Qte: "+dp.getQuantite()));

    }

    @Override
    public int getItemCount() {
        return detteProduits.size();
    }

    public void updateList(List<DetteProduit> newList) {
        detteProduits = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvPU, tvQte,tvPTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNom);
            tvPU = itemView.findViewById(R.id.tvPU);
            tvPTotal = itemView.findViewById(R.id.tvPTotal);
            tvQte = itemView.findViewById(R.id.tvQte);
        }
    }
}

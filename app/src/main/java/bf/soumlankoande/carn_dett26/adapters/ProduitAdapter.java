package bf.soumlankoande.carn_dett26.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.Produit;

public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder> {

    private List<Produit> produitList;
    private ProduitActionListener listener;

    public ProduitAdapter(List<Produit> produitList) {
        this.produitList = produitList;
    }

    public interface ProduitActionListener {
        void onEditProduit(Produit produit);
        void onDeleteProduit(Produit produit);
    }

    public void setListener(ProduitActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProduitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produit, parent, false);
        return new ProduitViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProduitViewHolder holder, int position) {
        Produit produit = produitList.get(position);

        holder.tvNom.setText(produit.getNom());
        holder.tvPU.setText("Prix : "+String.valueOf(produit.getPrix_unitaire())+" FCFA");
        holder.imgEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditProduit(produit);
            }
        });
        holder.imgDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteProduit(produit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return produitList != null ? produitList.size() : 0;
    }

    public static class ProduitViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvPU;
        ImageView imgEdit, imgDelete;

        public ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNom);
            tvPU = itemView.findViewById(R.id.tvPU);
            imgEdit = itemView.findViewById(R.id.imgEdit);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}

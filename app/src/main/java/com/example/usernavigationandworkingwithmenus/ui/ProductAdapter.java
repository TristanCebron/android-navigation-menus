package com.example.usernavigationandworkingwithmenus.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.usernavigationandworkingwithmenus.R;
import com.example.usernavigationandworkingwithmenus.data.Product;
import com.example.usernavigationandworkingwithmenus.util.Formatters;
import com.example.usernavigationandworkingwithmenus.util.ProductVisuals;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter za seznam (List View) in mrežo (Grid View) izdelkov.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private static final int TYPE_LIST = 0;
    private static final int TYPE_GRID = 1;

    private final List<Product> items = new ArrayList<>();
    private final OnProductClickListener listener;
    private final String[] categoryNames;
    private boolean grid;

    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.listener = listener;
        this.categoryNames = context.getResources().getStringArray(R.array.categories);
        setHasStableIds(true);
    }

    public void submit(List<Product> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    public void setGrid(boolean grid) {
        if (this.grid != grid) {
            this.grid = grid;
            notifyDataSetChanged();
        }
    }

    @Override
    public int getItemViewType(int position) {
        return grid ? TYPE_GRID : TYPE_LIST;
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_GRID ? R.layout.item_product_grid : R.layout.item_product_list;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        ProductVisuals.bind(h.imageBox, h.image, p, 14f);
        h.title.setText(p.title);
        if (h.subtitle != null) {
            String category = (p.category >= 0 && p.category < categoryNames.length) ? categoryNames[p.category] : "";
            h.subtitle.setText(h.itemView.getContext().getString(R.string.subtitle_brand_category, p.brand, category));
        }
        h.description.setText(p.shortDescription);
        h.price.setText(Formatters.price(p.price));
        h.favorite.setVisibility(p.favorite ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View imageBox;
        final ImageView image;
        final TextView title;
        final TextView subtitle;
        final TextView description;
        final TextView price;
        final ImageView favorite;

        ViewHolder(@NonNull View v) {
            super(v);
            imageBox = v.findViewById(R.id.product_image_box);
            image = v.findViewById(R.id.product_image);
            title = v.findViewById(R.id.product_title);
            subtitle = v.findViewById(R.id.product_subtitle);
            description = v.findViewById(R.id.product_description);
            price = v.findViewById(R.id.product_price);
            favorite = v.findViewById(R.id.product_favorite);
        }
    }
}

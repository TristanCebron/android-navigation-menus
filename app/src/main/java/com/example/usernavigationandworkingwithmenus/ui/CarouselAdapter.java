package com.example.usernavigationandworkingwithmenus.ui;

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
 * Adapter za horizontalni vrtiljak (Carousel) priporočenih izdelkov.
 */
public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.ViewHolder> {

    private final List<Product> items = new ArrayList<>();
    private final ProductAdapter.OnProductClickListener listener;

    public CarouselAdapter(ProductAdapter.OnProductClickListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submit(List<Product> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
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
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        ProductVisuals.bind(h.imageBox, h.image, p, 0f);
        h.title.setText(p.title);
        h.brand.setText(p.brand);
        h.price.setText(Formatters.price(p.price));
        h.favorite.setVisibility(p.favorite ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View imageBox;
        final ImageView image;
        final TextView title;
        final TextView brand;
        final TextView price;
        final ImageView favorite;

        ViewHolder(@NonNull View v) {
            super(v);
            imageBox = v.findViewById(R.id.carousel_image_box);
            image = v.findViewById(R.id.carousel_image);
            title = v.findViewById(R.id.carousel_title);
            brand = v.findViewById(R.id.carousel_brand);
            price = v.findViewById(R.id.carousel_price);
            favorite = v.findViewById(R.id.carousel_favorite);
        }
    }
}

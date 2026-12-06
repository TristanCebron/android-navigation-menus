package com.example.usernavigationandworkingwithmenus.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.usernavigationandworkingwithmenus.data.Product;

/**
 * FragmentStateAdapter za ViewPager2 – vsak zavihek (kategorija) je svoj fragment.
 */
public class CategoriesPagerAdapter extends FragmentStateAdapter {

    public CategoriesPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return ProductListFragment.newInstance(ProductListFragment.MODE_CATEGORY, position, false);
    }

    @Override
    public int getItemCount() {
        return Product.CATEGORY_COUNT;
    }
}

package com.example.usernavigationandworkingwithmenus.ui;

/**
 * Vmesnik, ki ga implementirajo aktivnosti, v katerih je ProductListFragment.
 */
public interface ProductListHost {

    /** Trenutni iskalni niz (SearchView v naslovni vrstici). */
    default String getSearchQuery() {
        return "";
    }

    /**
     * Klic ob izbiri izdelka. Vrne true, če ga gostitelj prikaže sam (tablica: Master/Detail
     * drug ob drugem), sicer fragment odpre DetailActivity.
     */
    default boolean onProductSelected(long productId) {
        return false;
    }

    default void onListCountChanged(int count) {
    }
}

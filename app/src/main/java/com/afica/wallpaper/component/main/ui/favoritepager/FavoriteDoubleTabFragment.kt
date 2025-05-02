package com.afica.wallpaper.component.main.ui.favoritepager

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.FavoriteFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.OnDeleteRequested
import com.afica.wallpaper.component.main.ui.fragment.seemore4k.SeeMoreWallpaperViewModel
import com.afica.wallpaper.component.main.ui.seemoredouble.SeeMoreDoubleAdapter
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentFavoriteDoubleTabBinding
import com.afica.wallpaper.utils.dialog.DialogManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue


@AndroidEntryPoint
class FavoriteDoubleTabFragment : BaseFragment<FragmentFavoriteDoubleTabBinding>() ,
    OnDeleteRequested {

    private val viewModel: FavoriteDoubleTabViewModel by viewModels()
    private lateinit var wallpaperAdapter: FavoriteDoubleTabAdapter
    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteDoubleTabBinding {
        return FragmentFavoriteDoubleTabBinding.inflate(layoutInflater, container, false)
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
    }

    private fun setupRecyclerView() {


        wallpaperAdapter = FavoriteDoubleTabAdapter(requireContext())

        viewBinding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = wallpaperAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    val spacing = 16
                    outRect.left = spacing / 2
                    outRect.right = spacing / 2
                    outRect.bottom = spacing / 2
                }
            })
        }

        wallpaperAdapter.onLongSelectionChanged = { isSelecting ->
            (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(isSelecting)
        }

    }

    override fun initData() {
        super.initData()
        viewModel.loadAllFavoriteDoubleWallpapers()
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.doubleWallpapers.observe(this) { wallpaperList ->
            wallpaperAdapter.setData(ArrayList(wallpaperList))

            if (wallpaperList.isEmpty()) {
                viewBinding.includedEmptyStatus.root.visibility = View.VISIBLE
                viewBinding.recyclerView.visibility = View.GONE
            } else {
                viewBinding.includedEmptyStatus.root.visibility = View.GONE
                viewBinding.recyclerView.visibility = View.VISIBLE
            }

        }

        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentDoubleWallpaper = wallpaper

            startActivity(Intent(requireContext(), ViewDoubleWallpaperActivity::class.java))
        }
    }

    override fun onPause() {
        super.onPause()
        wallpaperAdapter.toggleSelectionMode(false)
        (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(false)
    }

    override fun onDeleteClicked() {
        DialogManager.showDeleteDialog(
            context = requireContext(),
            gravity = Gravity.CENTER,
            onDeleteConfirmed = {
                val deletedItems = wallpaperAdapter.getSelectedItems()

                // Cập nhật liked = false cho các item đã chọn
                deletedItems.forEach { item ->
                    item.liked = false
                }
                viewModel.updateDoubleWallpapers(deletedItems)

                    // Tắt chế độ chọn
                    wallpaperAdapter.toggleSelectionMode(false)
                    (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(false)

            },
            onCancel = {
                // Tắt chế độ chọn nếu cancel
                wallpaperAdapter.toggleSelectionMode(false)
                (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(false)
            }
        )
    }
    }

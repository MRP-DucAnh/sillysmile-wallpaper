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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.FavoriteFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.OnDeleteRequested
import com.afica.wallpaper.component.main.ui.seemoresilly.SeeMoreSillyAdapter
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentFavoriteSillySmileTabBinding
import com.afica.wallpaper.utils.dialog.DialogManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavoriteSillySmileTabFragment : BaseFragment<FragmentFavoriteSillySmileTabBinding>() ,
    OnDeleteRequested {

    private val viewModel: FavoriteSillySmileTabViewModel by viewModels()
    private lateinit var wallpaperAdapter: FavoriteSillySmileTabAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteSillySmileTabBinding {
        return FragmentFavoriteSillySmileTabBinding.inflate(layoutInflater, container, false)
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
    }

    override fun initData() {
        super.initData()
        viewModel.loadAllSillySmiles()
    }


    private fun setupRecyclerView() {
        wallpaperAdapter = FavoriteSillySmileTabAdapter(requireContext())
        val layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutManager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_NONE

        viewBinding.recyclerView.apply {
            this.layoutManager = layoutManager
            adapter = wallpaperAdapter
            setHasFixedSize(true)
            itemAnimator = null

            viewTreeObserver.addOnGlobalLayoutListener {
                layoutManager.invalidateSpanAssignments()
            }
        }

        wallpaperAdapter.onLongSelectionChanged = { isSelecting ->
            (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(isSelecting)
        }
    }

//    private fun setupRecyclerView() {
//
//
//        wallpaperAdapter = FavoriteSillySmileTabAdapter(requireContext())
//
//        viewBinding.recyclerView.apply {
//            layoutManager = GridLayoutManager(context, 2)
//            adapter = wallpaperAdapter
//            addItemDecoration(object : RecyclerView.ItemDecoration() {
//                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
//                    val spacing = 16
//                    outRect.left = spacing / 2
//                    outRect.right = spacing / 2
//                    outRect.bottom = spacing / 2
//                }
//            })
//        }
//
//        wallpaperAdapter.onLongSelectionChanged = { isSelecting ->
//            (parentFragment as? FavoriteFragment)?.setVisibilityDeleteIcon(isSelecting)
//        }
//
//    }

    override fun initObserver() {
        super.initObserver()
        viewModel.sillySmiles.observe(this) { wallpaperList ->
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
            AppMemmory.currentLiveWallpaper = wallpaper
            AppMemmory.currentVideoPath = wallpaper.path
            startActivity(Intent(requireContext(), ShowLiveWallpaperActivity::class.java))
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
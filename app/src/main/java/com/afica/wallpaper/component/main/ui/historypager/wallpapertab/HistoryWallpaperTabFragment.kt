package com.afica.wallpaper.component.main.ui.historypager.wallpapertab

import android.content.Intent
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.OnDeleteRequested
import com.afica.wallpaper.component.main.ui.bottombarfragment.history.HistoryFragment
import com.afica.wallpaper.component.main.ui.favoritepager.FavoriteWallpaperTabAdapter
import com.afica.wallpaper.component.main.ui.favoritepager.FavoriteWallpaperTabViewModel
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.ShowWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentHistoryWallpaperTabBinding
import com.afica.wallpaper.utils.dialog.DialogManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryWallpaperTabFragment : BaseFragment<FragmentHistoryWallpaperTabBinding>(),
    OnDeleteRequested {

    private val viewModel: HistoryWallpaperTabViewModel by viewModels()
    private lateinit var wallpaperAdapter: FavoriteWallpaperTabAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentHistoryWallpaperTabBinding {
        return FragmentHistoryWallpaperTabBinding.inflate(layoutInflater, container, false)
    }

    companion object {
        fun newInstance() = HistoryWallpaperTabFragment()
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
    }

    override fun initData() {
        super.initData()
        viewModel.loadAllWallpapers()
    }


    private fun setupRecyclerView() {
        wallpaperAdapter = FavoriteWallpaperTabAdapter(requireContext())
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
            (parentFragment as? HistoryFragment)?.setVisibilityDeleteIcon(isSelecting)
        }
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.wallpapers.observe(this) { wallpaperList ->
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
            AppMemmory.currentWallpaper = wallpaper
            AppMemmory.sourceWallpaper = "history"
            startActivity(Intent(requireContext(), ShowWallpaperActivity::class.java))
        }
    }

    override fun onPause() {
        super.onPause()
        wallpaperAdapter.toggleSelectionMode(false)
        (parentFragment as? HistoryFragment)?.setVisibilityDeleteIcon(false)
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
                (parentFragment as? HistoryFragment)?.setVisibilityDeleteIcon(false)

            },
            onCancel = {
                // Tắt chế độ chọn nếu cancel
                wallpaperAdapter.toggleSelectionMode(false)
                (parentFragment as? HistoryFragment)?.setVisibilityDeleteIcon(false)
            }
        )
    }

}
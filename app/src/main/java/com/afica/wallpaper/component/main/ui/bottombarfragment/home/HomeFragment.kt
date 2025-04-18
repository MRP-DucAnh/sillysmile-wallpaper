package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>() {

    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private lateinit var sillySmileAdapter: SillySmileAdapter
    private lateinit var doublewallpaperAdapter: DoubleWallpaperAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentHomeBinding {
        return FragmentHomeBinding.inflate(layoutInflater, container, false)
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    override fun initObserver() {
        super.initObserver()
        observeViewModel()
        setupListeners()
    }

    private fun setupRecyclerView() {
        wallpaperAdapter = WallpaperAdapter(requireContext())
        viewBinding.recyclerView2.apply {
            adapter = wallpaperAdapter
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,  // Thay đổi từ VERTICAL sang HORIZONTAL
                false
            )
        }
    }

    private fun observeViewModel() {
        viewModel.wallpapers.observe(viewLifecycleOwner) { wallpaperList ->
            wallpaperAdapter.setData(ArrayList(wallpaperList))
        }
    }

    override fun initData() {
        super.initData()
        viewModel.loadImagesFromAssets(requireContext())
    }

    private fun setupListeners() {
        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentWallpaper = wallpaper
            findNavController().navigate(R.id.action_homeFragment_to_viewWallpaperFragment)

            AppMemmory.currentWallpapersPos = wallpaperAdapter.getItemPosition(wallpaper)
        }
    }

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.discoverwallpapers)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.icon_settings)
        viewBinding.toolBar.btnRight.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }



    }



}
package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.databinding.FragmentHomeBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>() {

    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private lateinit var sillySmileAdapter: SillySmileAdapter
    private lateinit var doubleWallpaperAdapter: DoubleWallpaperAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentHomeBinding {
        return FragmentHomeBinding.inflate(layoutInflater, container, false)
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()

        viewBinding.apply {
            btnSeemore1.setSafeOnClickListener {
                startAnimationSettingActivity()

            }
            btnSeemore2.setSafeOnClickListener {
                findNavController().navigate(R.id.action_homeFragment_to_seeMoreWallpaperFragment)
            }
        }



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
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }

        doubleWallpaperAdapter = DoubleWallpaperAdapter(requireContext())
        viewBinding.recyclerView3.apply {
            adapter = doubleWallpaperAdapter
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }

        sillySmileAdapter = SillySmileAdapter(requireContext())
        viewBinding.recyclerView1.apply {
            adapter = sillySmileAdapter
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }

    }

    private fun observeViewModel() {
        viewModel.wallpapers.observe(viewLifecycleOwner) { wallpaperList ->
            wallpaperAdapter.setData(ArrayList(wallpaperList))
        }

        viewModel.doubleWallpapers.observe(viewLifecycleOwner) { wallpaperList ->
            doubleWallpaperAdapter.setData(ArrayList(wallpaperList))
        }

        viewModel.sillySmiles.observe(viewLifecycleOwner) { sillyList ->
            sillySmileAdapter.setData(ArrayList(sillyList))
        }

        viewBinding.recyclerView1.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val firstVisibleItem = layoutManager.findFirstCompletelyVisibleItemPosition()
                if (firstVisibleItem != RecyclerView.NO_POSITION) {
                    sillySmileAdapter.onViewVisible(firstVisibleItem)
                }
            }
        })

    }

    override fun initData() {
        super.initData()
        viewModel.loadImagesFromAssets(requireContext())
        viewModel.loadDoubleWallpaperFromAssets(requireContext(), 5, true)
        viewModel.loadSillySmilesFromAssets(requireContext())
    }

    private fun setupListeners() {
        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentWallpaper = wallpaper
            findNavController().navigate(R.id.action_homeFragment_to_viewWallpaperFragment)

            AppMemmory.currentWallpapersPos = wallpaperAdapter.getItemPosition(wallpaper)
        }


        doubleWallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentDoubleWallpaper = wallpaper
//            findNavController().navigate(R.id.action_homeFragment_to_viewDoubleWallpaperFragment)
            startActivity(
                Intent(requireContext(), ViewDoubleWallpaperActivity::class.java)
            )
        }

        sillySmileAdapter.onClick = { wallpaper ->
            AppMemmory.currentVideoPath = wallpaper.path
//            findNavController().navigate(R.id.action_homeFragment_to_viewDoubleWallpaperFragment)
            startActivity(
                Intent(requireContext(), AnimationSettingActivity::class.java)
            )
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

    private fun startAnimationSettingActivity() {
        AppMemmory.currentVideoPath = "video/3.mp4"
        startActivity(Intent(requireContext(), AnimationSettingActivity::class.java))
    }

}
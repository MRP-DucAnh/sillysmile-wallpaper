package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.seemoredouble.SeeMoreDoubleActivity
import com.afica.wallpaper.component.main.ui.seemoresilly.SeeMoreSillyActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentHomeBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.faltenreich.skeletonlayout.applySkeleton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                startSeeMoreSillyActivity()

            }
            btnSeemore2.setSafeOnClickListener {
                findNavController().navigate(R.id.action_homeFragment_to_seeMoreWallpaperFragment)
            }

            btnSeemore3.setSafeOnClickListener {
                startSeeMoreDoulbeActivity()
            }

            btnExplore.setSafeOnClickListener {
                findNavController().navigate(R.id.action_homeFragment_to_seeMoreWallpaperFragment)
            }
        }

        viewBinding.recyclerView1.setItemViewCacheSize(5)
        viewBinding.recyclerView2.setItemViewCacheSize(5)
        viewBinding.recyclerView3.setItemViewCacheSize(5)

        val state1 = viewBinding.recyclerView1.layoutManager?.onSaveInstanceState()
        val state2 = viewBinding.recyclerView2.layoutManager?.onSaveInstanceState()
        val state3 = viewBinding.recyclerView3.layoutManager?.onSaveInstanceState()

        val skeleton1 = viewBinding.recyclerView1.applySkeleton(R.layout.item_live, itemCount = 10)
        val skeleton2 = viewBinding.recyclerView2.applySkeleton(R.layout.item_wallpaper, itemCount = 10)
        val skeleton3 = viewBinding.recyclerView3.applySkeleton(R.layout.item_double_wallpaper, itemCount = 10)

        skeleton1.showSkeleton()
        skeleton2.showSkeleton()
        skeleton3.showSkeleton()

        lifecycleScope.launch {
            delay(500)
            skeleton1.showOriginal()
            skeleton2.showOriginal()
            skeleton3.showOriginal()

            // Khôi phục scroll
            delay(100) // giúp đảm bảo adapter đã gắn dữ liệu xong
            viewBinding.recyclerView1.layoutManager?.onRestoreInstanceState(state1)
            viewBinding.recyclerView2.layoutManager?.onRestoreInstanceState(state2)
            viewBinding.recyclerView3.layoutManager?.onRestoreInstanceState(state3)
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



    }

    override fun initData() {
        super.initData()
        // Kiểm tra xem liệu dữ liệu đã được tải chưa trước khi gọi loadImagesFromAssets
        if (viewModel.wallpapers.value.isNullOrEmpty()) {
            viewModel.loadImagesFromAssets(requireContext(), 10)
        }
        if (viewModel.doubleWallpapers.value.isNullOrEmpty()) {
            viewModel.loadDoubleWallpaperFromAssets(requireContext(), 5, true)
        }
        // Gọi loadSillySmilesFromAssets nếu cần
        if (viewModel.sillySmiles.value.isNullOrEmpty()) {
            viewModel.loadSillySmilesFromAssets(requireContext(),5,true)
        }
    }


    private fun setupListeners() {
        wallpaperAdapter.onClick = { wallpaper ->

            (requireActivity() as? HomeActivity)?.showInterHomeAds {
                AppMemmory.currentWallpaper = wallpaper
                AppMemmory.sourceWallpaper = "all"
                findNavController().navigate(R.id.action_homeFragment_to_viewWallpaperFragment)

                AppMemmory.currentWallpapersPos = wallpaperAdapter.getItemPosition(wallpaper)
            }

        }


        doubleWallpaperAdapter.onClick = { wallpaper ->

            (requireActivity() as? HomeActivity)?.showInterHomeAds {
                AppMemmory.currentDoubleWallpaper = wallpaper
//            findNavController().navigate(R.id.action_homeFragment_to_viewDoubleWallpaperFragment)
                startActivity(
                    Intent(requireContext(), ViewDoubleWallpaperActivity::class.java)
                )
            }

        }

        sillySmileAdapter.onClick = { wallpaper ->
            (requireActivity() as? HomeActivity)?.showInterHomeAds {
                AppMemmory.currentVideoPath = wallpaper.path
                AppMemmory.currentLiveWallpaper = wallpaper
//            findNavController().navigate(R.id.action_homeFragment_to_viewDoubleWallpaperFragment)
                startActivity(
                    Intent(requireContext(), ShowLiveWallpaperActivity::class.java)
                )
            }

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

    private fun startSeeMoreSillyActivity() {
        startActivity(Intent(requireContext(), SeeMoreSillyActivity::class.java))
    }

    private fun startSeeMoreDoulbeActivity() {
        startActivity(Intent(requireContext(), SeeMoreDoubleActivity::class.java))
    }


}
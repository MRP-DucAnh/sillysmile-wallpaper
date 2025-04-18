package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>() {

    private val viewModel: HomeViewModel by viewModels()
//    private lateinit var homeAdapter: HomeAdapter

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


//        homeAdapter = HomeAdapter(requireContext())
//
//        viewBinding.recyclerView.apply {
//            layoutManager = GridLayoutManager(context, 2)
//            adapter = homeAdapter
//            addItemDecoration(object : RecyclerView.ItemDecoration() {
//                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
//                    val spacing = 16
//                    outRect.left = spacing / 2
//                    outRect.right = spacing / 2
//                    outRect.bottom = spacing / 2
//                }
//            })
//        }
    }

    private fun observeViewModel() {
//        lifecycleScope.launch {
//            viewModel.screenThemes.collect { themes ->
//                homeAdapter.setData(ArrayList(themes))
//
//
//            }
//
//
//        }
    }

    override fun initData() {
        super.initData()

    }

    private fun setupListeners() {
//        homeAdapter.onClick = { theme ->
//            AppMemmory.currentSampleTheme = theme
//            startActivity(
//                Intent(requireContext(), HomeActivity::class.java)
//            )
//        }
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
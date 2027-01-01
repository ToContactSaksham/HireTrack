package com.hiretrack.app

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager

/** Debug builds only. Filter Logcat by "Lifecycle" to watch Activity and Fragment callbacks. */
object LifecycleLogger : Application.ActivityLifecycleCallbacks {
    private const val TAG = "Lifecycle"

    private fun log(owner: Any, event: String) {
        Log.d(TAG, "${owner.javaClass.simpleName}: $event")
    }

    private val fragments = object : FragmentManager.FragmentLifecycleCallbacks() {
        override fun onFragmentAttached(fm: FragmentManager, f: Fragment, context: Context) = log(f, "onAttach")
        override fun onFragmentCreated(fm: FragmentManager, f: Fragment, savedInstanceState: Bundle?) = log(f, "onCreate")
        override fun onFragmentViewCreated(fm: FragmentManager, f: Fragment, v: View, savedInstanceState: Bundle?) = log(f, "onViewCreated")
        override fun onFragmentStarted(fm: FragmentManager, f: Fragment) = log(f, "onStart")
        override fun onFragmentResumed(fm: FragmentManager, f: Fragment) = log(f, "onResume")
        override fun onFragmentPaused(fm: FragmentManager, f: Fragment) = log(f, "onPause")
        override fun onFragmentStopped(fm: FragmentManager, f: Fragment) = log(f, "onStop")
        override fun onFragmentViewDestroyed(fm: FragmentManager, f: Fragment) = log(f, "onDestroyView")
        override fun onFragmentDestroyed(fm: FragmentManager, f: Fragment) = log(f, "onDestroy")
        override fun onFragmentDetached(fm: FragmentManager, f: Fragment) = log(f, "onDetach")
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        log(activity, "onCreate")
        (activity as? FragmentActivity)?.supportFragmentManager
            ?.registerFragmentLifecycleCallbacks(fragments, true)
    }

    override fun onActivityStarted(activity: Activity) = log(activity, "onStart")
    override fun onActivityResumed(activity: Activity) = log(activity, "onResume")
    override fun onActivityPaused(activity: Activity) = log(activity, "onPause")
    override fun onActivityStopped(activity: Activity) = log(activity, "onStop")
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = log(activity, "onSaveInstanceState")
    override fun onActivityDestroyed(activity: Activity) = log(activity, "onDestroy")
}

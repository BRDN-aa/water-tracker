package com.example.watertracker

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.watertracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private var firstName = ""
    private var lastName = ""
    private var gender = ""
    private var age = 0
    private var height = 0
    private var weight = 0.0

    private var dailyNorm = 2000
    private var currentAmount = 0

    companion object {
        const val GLASS_ML = 250
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnInfo.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        binding.btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java).apply {
                putExtra("firstName", firstName)
                putExtra("lastName", lastName)
                putExtra("gender", gender)
                putExtra("age", age)
                putExtra("height", height)
                putExtra("weight", weight)
                putExtra("norm", dailyNorm)
                putExtra("current", currentAmount)
            }
            startActivity(intent)
        }

        binding.btnContinueStep1.setOnClickListener { validateAndCalculateNorm() }
        binding.btnContinueStep2.setOnClickListener { showTracker() }
        binding.btnAddGlass.setOnClickListener { addGlass() }
    }

    private fun validateAndCalculateNorm() {
        val fn = binding.etFirstName.text.toString().trim()
        val ln = binding.etLastName.text.toString().trim()
        val a = binding.etAge.text.toString().toIntOrNull()
        val h = binding.etHeight.text.toString().toIntOrNull()
        val w = binding.etWeight.text.toString().replace(',', '.').toDoubleOrNull()

        val genderSelected = when (binding.rgGender.checkedRadioButtonId) {
            R.id.rbMale -> "male"
            R.id.rbFemale -> "female"
            else -> ""
        }

        if (fn.isEmpty() || ln.isEmpty() || a == null || h == null || w == null ||
            genderSelected.isEmpty() || a <= 0 || h <= 0 || w <= 0
        ) {
            binding.tvTitle.text = getString(R.string.error_fill_fields)
            return
        }

        firstName = fn
        lastName = ln
        age = a
        height = h
        weight = w
        gender = genderSelected

        dailyNorm = calculateNorm(gender, age, height, weight)

        binding.tvNorm.text = "Ваша норма воды: $dailyNorm мл в день\n(~${dailyNorm / GLASS_ML} стаканов по 250 мл)"

        binding.step1Container.isVisible = false
        binding.step2Container.isVisible = true
    }

    private fun calculateNorm(gender: String, age: Int, height: Int, weight: Double): Int {
        var norm = weight * 30.0
        norm *= if (gender == "male") 1.10 else 0.90
        if (age > 50) norm *= 1.10
        if (height > 180) norm *= 1.05
        else if (height < 160) norm *= 0.95
        return (norm / 50.0).toInt() * 50
    }

    private fun showTracker() {
        binding.step2Container.isVisible = false
        binding.step3Container.isVisible = true
        binding.btnProfile.isVisible = true
        binding.llGlasses.removeAllViews()
        updateCounter()
    }

    private fun addGlass() {
        currentAmount += GLASS_ML
        addGlassIcon()
        updateCounter()
    }

    private fun addGlassIcon() {
        val sizePx = (40 * resources.displayMetrics.density).toInt()
        val image = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                marginEnd = (4 * resources.displayMetrics.density).toInt()
            }
            setImageResource(R.drawable.ic_glass_full)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        binding.llGlasses.addView(image)
        // Автопрокрутка в конец
        binding.hsvGlasses.post {
            binding.hsvGlasses.fullScroll(ViewGroup.FOCUS_RIGHT)
        }
    }

    private fun updateCounter() {
        binding.tvCounter.text = "$currentAmount мл / $dailyNorm мл"

        if (currentAmount >= dailyNorm) {
            binding.tvSuccess.isVisible = true
            binding.tvSuccess.text = getString(R.string.goal_reached) + "\n" +
                    getString(R.string.goal_keep_going)
            binding.step3Container.setBackgroundColor(0x2200FF00)
        } else {
            binding.tvSuccess.isVisible = false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        resetToStep1()
    }

    private fun resetToStep1() {
        firstName = ""
        lastName = ""
        gender = ""
        age = 0
        height = 0
        weight = 0.0
        dailyNorm = 2000
        currentAmount = 0

        binding.etFirstName.setText("")
        binding.etLastName.setText("")
        binding.rgGender.clearCheck()
        binding.etAge.setText("")
        binding.etHeight.setText("")
        binding.etWeight.setText("")
        binding.llGlasses.removeAllViews()
        binding.tvSuccess.isVisible = false
        binding.btnProfile.isVisible = false
        binding.step3Container.setBackgroundColor(0)

        binding.step1Container.isVisible = true
        binding.step2Container.isVisible = false
        binding.step3Container.isVisible = false
        binding.tvTitle.text = getString(R.string.title_water_tracker)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
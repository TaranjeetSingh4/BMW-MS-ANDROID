package com.appventurez.bmwms.cbwtf.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter

import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper

import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher

import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat

import androidx.fragment.app.Fragment
import com.appventurez.bmwms.network.RetrofitClient
import com.appventurez.bmwms.utils.CrashlyticsHelper
import okhttp3.Call as OkHttpCall
import okhttp3.Callback as OkHttpCallback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.Request as OkHttpRequest
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response as OkHttpResponse
import android.media.ExifInterface
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat

import java.util.Locale
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room

import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest

import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.github.douglasjunior.bluetoothclassiclibrary.BluetoothStatus
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.OnTokenCanceledListener
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.zxing.BarcodeFormat
import com.google.zxing.ResultPoint
import com.google.zxing.client.android.BeepManager
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.journeyapps.barcodescanner.camera.CameraSettings
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionDeniedResponse
import com.karumi.dexter.listener.PermissionGrantedResponse
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import com.karumi.dexter.listener.single.PermissionListener
import com.mukesh.OtpView
import com.appventurez.bmwms.R
import com.appventurez.bmwms.adapters.BluetoothDevicesAdapter
import com.appventurez.bmwms.bluetooth.MyBluetoothService
import com.appventurez.bmwms.cbwtf.adapters.HospitalAdapter
import com.appventurez.bmwms.cbwtf.models.ReportsModel
import com.appventurez.bmwms.classes.AppStrings
import com.appventurez.bmwms.classes.MSP
import com.appventurez.bmwms.classes.VolleySingleton
import com.appventurez.bmwms.database.HospitalDao
import com.appventurez.bmwms.database.HospitalModel
import com.appventurez.bmwms.database.MyDatabase
import com.appventurez.bmwms.models.BluetoothDevicesModel

import org.json.JSONArray
import org.json.JSONObject
import java.text.DecimalFormat
import java.util.ArrayList
import java.util.Arrays
import java.util.Date
import java.util.HashMap

import me.aflak.bluetooth.Bluetooth

class CbwtfHcfScanFragment : Fragment(), BluetoothDevicesAdapter.EventListener, MyBluetoothService.MyEventListener, HospitalAdapter.MyHospitalEventListener {

    private var rootView: View? = null

    var loginAs: Int = 0

    private var codeTv: TextView? = null
    private var appbar_tv: TextView? = null
    private var location_tv: TextView? = null
    private var hcf_name: TextView? = null
    private var total_bags: TextView? = null
    private var total_waste_weight: TextView? = null
    private var weight_hcf_name: TextView? = null
    private var empty_tv: TextView? = null
    private var attendanceStatusTv: TextView? = null
    private var scanButton: MaterialButton? = null
    private var attendanceButton: MaterialButton? = null
    private var appBarLogo: ImageView? = null
    private var backButton: ImageView? = null
    private var hcf_reset_button: ImageView? = null
    private var attendanceCard: MaterialCardView? = null
    private var switchMaterial: SwitchMaterial? = null

    var isCameraPermissionGranted: Boolean = false
    var isLocationGranted: Boolean = false

    private var fusedLocationProviderClient: FusedLocationProviderClient? = null
    private var geocoder: Geocoder? = null

    var latitude: Double = 0.0
    var longitude: Double = 0.0

    var scanMode: Int = 0

    //Bluetooth
    private var alertDialog: AlertDialog? = null
    private var bluetooth: Bluetooth? = null
    private var blRv: RecyclerView? = null
    private val bluetoothDevicesModel: MutableList<BluetoothDevicesModel> = ArrayList()
    private var bluetoothDevicesAdapter: BluetoothDevicesAdapter? = null
    private var weight_tv: TextView? = null
    private var weight_type: TextView? = null

    private var myBluetoothService: MyBluetoothService? = null
    private var weightView: ConstraintLayout? = null
    private var weight_img: ImageView? = null
    private var weight_close: ImageView? = null
    private var weight_type_img: ImageView? = null

    var bluetoothConnected: Boolean = false

    private var weight_rv: RecyclerView? = null
    private var myDatabase: MyDatabase? = null
    private var hospitalDao: HospitalDao? = null

    private var add_weight_button: MaterialButton? = null
    private var submit_button: MaterialButton? = null
    private var isSubmissionInProgress = false

    private val hospitalModels: MutableList<HospitalModel> = ArrayList()
    private var hospitalAdapter: HospitalAdapter? = null

    var finalWeight: String = "000.000"
    var scannedQrCode: String = "0"
    var scannedHcfCode: String = "0"

    private var loading_ll: LinearLayout? = null

    var dataSize: Int = 0
    var scanType: Int = 0

    private val reportsModels: MutableList<ReportsModel> = ArrayList()

    private var barcodeView: DecoratedBarcodeView? = null
    private var beepManager: BeepManager? = null
    private var lastText: String? = null
    private var isWeightAdded: Boolean? = true
    private var isFirstScanHCF: Boolean? = false

    private var captureWeighingPhotoButton: MaterialButton? = null
    private var weighingPhotoPreviewLayout: LinearLayout? = null
    private var weighingPhotoThumbnail: ImageView? = null
    private var weighingPhotoSizeTv: TextView? = null
    private var weighingPhotoRetakeBtn: MaterialButton? = null
    private var weighingPhotoRemoveBtn: MaterialButton? = null
    private var currentPhotoPath: String? = null

    private fun getFormattedFileSize(file: File): String {
        val bytes = file.length()
        return when {
            bytes >= 1024 * 1024 -> String.format(Locale.getDefault(), "Size: %.2f MB", bytes.toDouble() / (1024 * 1024))
            bytes >= 1024 -> String.format(Locale.getDefault(), "Size: %.2f KB", bytes.toDouble() / 1024)
            else -> "Size: $bytes Bytes"
        }
    }

    private fun rotateBitmapIfRequired(bitmap: Bitmap, filePath: String): Bitmap {
        try {
            val exif = ExifInterface(filePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_UNDEFINED
            )
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees != 0f) {
                val matrix = Matrix()
                matrix.postRotate(degrees)
                return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking EXIF orientation", e)
        }
        return bitmap
    }

    private fun compressImageFile(filePath: String): Boolean {
        try {
            val file = File(filePath)
            if (!file.exists()) return false

            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, options)

            var inSampleSize = 1
            val reqWidth = 1080
            val reqHeight = 1080
            if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                    inSampleSize *= 2
                }
            }

            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            var bitmap = BitmapFactory.decodeFile(filePath, decodeOptions) ?: return false
            bitmap = rotateBitmapIfRequired(bitmap, filePath)

            var quality = 80
            val outStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outStream)

            while (outStream.toByteArray().size >= 2 * 1024 * 1024 && quality > 20) {
                outStream.reset()
                quality -= 15
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outStream)
            }

            val fos = FileOutputStream(file)
            fos.write(outStream.toByteArray())
            fos.flush()
            fos.close()
            outStream.close()
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error compressing image", e)
            return false
        }
    }

    private fun updateMainPhotoUI() {
        if (!currentPhotoPath.isNullOrEmpty()) {
            val file = File(currentPhotoPath!!)
            if (file.exists()) {
                var bitmap = BitmapFactory.decodeFile(file.absolutePath)
                if (bitmap != null) {
                    bitmap = rotateBitmapIfRequired(bitmap, file.absolutePath)
                    weighingPhotoThumbnail?.setImageBitmap(bitmap)
                    weighingPhotoPreviewLayout?.visibility = View.VISIBLE
                    captureWeighingPhotoButton?.visibility = View.GONE

                    val sizeText = getFormattedFileSize(file)
                    weighingPhotoSizeTv?.text = sizeText
                    return
                }
            }
        }
        weighingPhotoPreviewLayout?.visibility = View.GONE
        captureWeighingPhotoButton?.visibility = View.VISIBLE
    }

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Log.d(TAG, "takePhotoLauncher RESULT_OK, currentPhotoPath=$currentPhotoPath")
            var fileSaved = false
            if (!currentPhotoPath.isNullOrEmpty()) {
                val file = File(currentPhotoPath!!)
                if (file.exists() && file.length() > 0) {
                    compressImageFile(currentPhotoPath!!)
                    updateMainPhotoUI()
                    fileSaved = true
                }
            }

            if (!fileSaved) {
                // Fallback: Check if camera returned bitmap thumbnail in result extras
                val bundle = result.data?.extras
                val bitmap = bundle?.get("data") as? Bitmap
                if (bitmap != null) {
                    try {
                        val photoFile = createImageFile()
                        currentPhotoPath = photoFile.absolutePath
                        val fos = FileOutputStream(photoFile)
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                        fos.flush()
                        fos.close()
                        compressImageFile(currentPhotoPath!!)
                        updateMainPhotoUI()
                        fileSaved = true
                    } catch (e: Exception) {
                        Log.e(TAG, "Error saving fallback bitmap from camera result", e)
                    }
                }
            }

            if (!fileSaved) {
                showToast("Failed to save captured photo. Please try again.")
                updateMainPhotoUI()
            }
        } else {
            Log.d(TAG, "takePhotoLauncher canceled or failed, resultCode=${result.resultCode}")
            if (currentPhotoPath != null && File(currentPhotoPath!!).exists() && File(currentPhotoPath!!).length() > 0) {
                updateMainPhotoUI()
            } else {
                currentPhotoPath = null
                updateMainPhotoUI()
            }
        }
    }

    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: IOException) {
            Log.e(TAG, "Error creating image file", ex)
            null
        }

        if (photoFile == null) {
            showToast("Unable to create file for photo storage")
            return
        }

        currentPhotoPath = photoFile.absolutePath
        val photoURI: Uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireActivity().packageName}.provider",
            photoFile
        )

        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

        val pm = requireContext().packageManager
        val resInfoList = pm.queryIntentActivities(takePictureIntent, PackageManager.MATCH_DEFAULT_ONLY)
        for (resolveInfo in resInfoList) {
            val packageName = resolveInfo.activityInfo.packageName
            requireContext().grantUriPermission(
                packageName,
                photoURI,
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        try {
            takePhotoLauncher.launch(takePictureIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error launching camera intent", e)
            showToast("No camera application found to perform operation")
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("WEIGHING_${timeStamp}_", ".jpg", storageDir)
    }

    private fun md5(input: String): String {
        try {
            val md = java.security.MessageDigest.getInstance("MD5")
            val digested = md.digest(input.toByteArray())
            return digested.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            return System.currentTimeMillis().toString()
        }
    }

    private fun resetFormAndPhotoUI() {
        total_bags?.text = resources.getString(R.string._0)
        total_waste_weight?.text = resources.getString(R.string.zero_weight)
        dataSize = 0
        hospitalModels.clear()
        hospitalAdapter?.notifyDataSetChanged()
        currentPhotoPath = null
        updateMainPhotoUI()
        getQRData(AppStrings.get_all_report)
    }

    private fun beginSubmission(): Boolean {
        if (isSubmissionInProgress) return false

        isSubmissionInProgress = true
        submit_button?.isEnabled = false
        submit_button?.text = getString(R.string.submitting)
        return true
    }

    private fun finishSubmission() {
        isSubmissionInProgress = false
        submit_button?.isEnabled = true
        submit_button?.setText(R.string.submit)
        loading_ll?.visibility = View.GONE
    }

    private fun submitRescan() {
        if (isSubmissionInProgress) return
        if (currentPhotoPath.isNullOrEmpty() || !File(currentPhotoPath!!).exists()) {
            showToast("Please capture weighing scale photo using camera first")
            return
        }
        if (hospitalModels.isEmpty()) {
            showToast("No scan data to submit")
            return
        }

        if (loading_ll != null) loading_ll!!.visibility = View.VISIBLE

        val dateTimeStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val jsonArray = JSONArray()

        val opId = MSP.getInstance(requireContext()).getStringData(AppStrings.userID)

        for (i in 0 until hospitalModels.size) {
            val model = hospitalModels[i]
            val itemObj = JSONObject()
            itemObj.put("hospital_id", model.hcf_code.trim())
            itemObj.put("seq_no", model.qr_code.trim())

            val totalWeightStr = model.waste_weight.trim() + "." + model.waste_weight_g.trim()
            val weightDouble = totalWeightStr.toDoubleOrNull() ?: 0.0
            itemObj.put("weight", weightDouble)

            itemObj.put("receiving_date", dateTimeStr)
            itemObj.put("operator_id", if (opId.isEmpty()) "1" else opId)
            itemObj.put("receiving_address", "$latitude,$longitude")
            itemObj.put("color", model.waste_color.trim().uppercase())
            jsonArray.put(itemObj)
        }

        val jsonString = jsonArray.toString()
        val url = AppStrings.cbwtf_scan_submit

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("json", jsonString)

        val photoFile = File(currentPhotoPath!!)
        if (photoFile.exists()) {
            val seqNo = hospitalModels[0].qr_code ?: "img"
            val timeStamp = System.currentTimeMillis().toString()
            val fileName = md5(seqNo + timeStamp) + ".jpg"

            val mediaType = "image/jpeg".toMediaTypeOrNull()
            val requestBody = photoFile.asRequestBody(mediaType)
            builder.addFormDataPart("weighing_photo", fileName, requestBody)

            Log.d(TAG, "===== [RESCAN REQUEST SENT] MULTIPART WEIGHING PHOTO =====")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "json param: $jsonString")
            Log.d(TAG, "weighing_photo file name: $fileName")
            Log.d(TAG, "Local File: ${photoFile.absolutePath}")
            Log.d(TAG, "File Size: ${photoFile.length() / 1024} KB")
            Log.d(TAG, "========================================================")
        }

        val requestBody = builder.build()
        val request = OkHttpRequest.Builder()
            .url(url)
            .post(requestBody)
            .build()

        if (!beginSubmission()) return

        RetrofitClient.okHttpClient.newCall(request).enqueue(object : OkHttpCallback {
            override fun onFailure(call: OkHttpCall, e: IOException) {
                Log.e(TAG, "===== [RESCAN FAILED] =====")
                Log.e(TAG, "URL: $url | Error: ${e.message}", e)
                Log.e(TAG, "==========================")
                activity?.runOnUiThread {
                    finishSubmission()
                    showToast("Network Error: ${e.localizedMessage}")
                }
            }

            override fun onResponse(call: OkHttpCall, response: OkHttpResponse) {
                val httpRequestSucceeded = response.isSuccessful
                val responseStr = try {
                    response.use { it.body?.string() ?: "" }
                } catch (e: IOException) {
                    Log.e(TAG, "Unable to read rescan response", e)
                    activity?.runOnUiThread {
                        finishSubmission()
                        showToast("Error processing response")
                    }
                    return
                }
                Log.d(TAG, "===== [RESCAN RESPONSE] =====")
                Log.d(TAG, "URL: $url | Response: $responseStr")
                Log.d(TAG, "=============================")

                activity?.runOnUiThread {
                    finishSubmission()
                    try {
                        val jsonObject = JSONObject(responseStr)
                        if (httpRequestSucceeded && jsonObject.optString("status").equals("success", ignoreCase = true)) {
                            val msg = jsonObject.optString("message", "Successfully uploaded all rescans.")
                            showToast(msg)
                            resetFormAndPhotoUI()
                        } else {
                            val msg = jsonObject.optString("message", "Rescan Submission Failed")
                            showToast(msg)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "submitRescan Exception: ", e)
                        showToast("Error processing response")
                    }
                }
            }
        })
    }

    private fun submitFirstScan() {
        if (isSubmissionInProgress) return
        if (currentPhotoPath.isNullOrEmpty() || !File(currentPhotoPath!!).exists()) {
            showToast("Please capture weighing scale photo using camera first")
            return
        }
        if (hospitalModels.isEmpty()) {
            showToast("No scan data to submit")
            return
        }

        if (loading_ll != null) loading_ll!!.visibility = View.VISIBLE

        val date = DateFormat.format("yyyy-MM-dd", Date().time).toString()
        val jsonArray = JSONArray()

        val opName = MSP.getInstance(requireContext()).getStringData(AppStrings.userID)
        val adminId = MSP.getInstance(requireContext()).getStringData(AppStrings.userCbwtfID)

        for (i in 0 until hospitalModels.size) {
            val model = hospitalModels[i]
            val itemObj = JSONObject()
            itemObj.put("barcodeID", 2)
            itemObj.put("hospital_id", model.hcf_code.trim())
            itemObj.put("seq_no", model.qr_code.trim())
            itemObj.put("operator_name", if (opName.isEmpty()) "1" else opName)
            itemObj.put("admin_id", if (adminId.isEmpty()) "2040" else adminId)

            val totalWeightStr = model.waste_weight.trim() + "." + model.waste_weight_g.trim()
            val weightDouble = totalWeightStr.toDoubleOrNull() ?: 0.0
            itemObj.put("weight", weightDouble)

            itemObj.put("type", model.waste_color.trim().uppercase())
            itemObj.put("year", date)
            itemObj.put("handhover_address", "$latitude,$longitude")
            itemObj.put("attenden_status", "collected")
            jsonArray.put(itemObj)
        }

        val jsonString = jsonArray.toString()
        val url = AppStrings.scanning_hcf_side

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("json", jsonString)

        val photoFile = File(currentPhotoPath!!)
        if (photoFile.exists()) {
            val seqNo = hospitalModels[0].qr_code ?: "img"
            val timeStamp = System.currentTimeMillis().toString()
            val fileName = md5(seqNo + timeStamp) + ".jpg"

            val mediaType = "image/jpeg".toMediaTypeOrNull()
            val requestBody = photoFile.asRequestBody(mediaType)
            builder.addFormDataPart("weighing_photo", fileName, requestBody)

            Log.d(TAG, "===== [FIRST SCAN REQUEST SENT] MULTIPART WEIGHING PHOTO =====")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "json param: $jsonString")
            Log.d(TAG, "weighing_photo file name: $fileName")
            Log.d(TAG, "Local File: ${photoFile.absolutePath}")
            Log.d(TAG, "File Size: ${photoFile.length() / 1024} KB")
            Log.d(TAG, "==========================================================")
        }

        val requestBody = builder.build()
        val request = OkHttpRequest.Builder()
            .url(url)
            .post(requestBody)
            .build()

        if (!beginSubmission()) return

        RetrofitClient.okHttpClient.newCall(request).enqueue(object : OkHttpCallback {
            override fun onFailure(call: OkHttpCall, e: IOException) {
                Log.e(TAG, "===== [FIRST SCAN FAILED] =====")
                Log.e(TAG, "URL: $url | Error: ${e.message}", e)
                Log.e(TAG, "===============================")
                activity?.runOnUiThread {
                    finishSubmission()
                    showToast("Network Error: ${e.localizedMessage}")
                }
            }

            override fun onResponse(call: OkHttpCall, response: OkHttpResponse) {
                val httpRequestSucceeded = response.isSuccessful
                val responseStr = try {
                    response.use { it.body?.string() ?: "" }
                } catch (e: IOException) {
                    Log.e(TAG, "Unable to read first scan response", e)
                    activity?.runOnUiThread {
                        finishSubmission()
                        showToast("Error processing response")
                    }
                    return
                }
                Log.d(TAG, "===== [FIRST SCAN RESPONSE] =====")
                Log.d(TAG, "URL: $url | Response: $responseStr")
                Log.d(TAG, "=================================")

                activity?.runOnUiThread {
                    finishSubmission()
                    try {
                        val jsonObject = JSONObject(responseStr)
                        if (httpRequestSucceeded && jsonObject.optString("status").equals("success", ignoreCase = true)) {
                            val msg = jsonObject.optString("message", "Successfully uploaded data!")
                            showToast(msg)
                            resetFormAndPhotoUI()
                        } else {
                            val msg = jsonObject.optString("message", "Submission Failed")
                            showToast(msg)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "submitFirstScan Exception: ", e)
                        showToast("Error processing response")
                    }
                }
            }
        })
    }



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (rootView == null) {
            rootView = inflater.inflate(R.layout.fragment_cbwtf_hcf_scan, container, false)

            myDatabase = Room.databaseBuilder(requireContext(), MyDatabase::class.java, "hospital_data").fallbackToDestructiveMigration().build()
            hospitalDao = myDatabase!!.hospitalDao()

            fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity())
            geocoder = Geocoder(requireContext())
            checkLocationPermission()
            preloadSamplePhoto()

            if (savedInstanceState != null && currentPhotoPath.isNullOrEmpty()) {
                currentPhotoPath = savedInstanceState.getString("KEY_CURRENT_PHOTO_PATH")
            }

            val args = arguments
            if (args != null) {
                scanType = args.getInt("scanType")
            }

            getQRData(AppStrings.get_all_report)

            attendanceButton = rootView!!.findViewById(R.id.cbwtf_hcf_scan_attendance_button)
            attendanceCard = rootView!!.findViewById(R.id.attendance_card)
            attendanceStatusTv = rootView!!.findViewById(R.id.attendance_status_tv)
            empty_tv = rootView!!.findViewById(R.id.empty_tv)
            weight_type_img = rootView!!.findViewById(R.id.weight_type_img)
            weight_hcf_name = rootView!!.findViewById(R.id.weight_hcf_name)
            hcf_reset_button = rootView!!.findViewById(R.id.cbwtf_hcf_scan_reset)
            total_bags = rootView!!.findViewById(R.id.weight_total_bags)
            total_waste_weight = rootView!!.findViewById(R.id.weight_total_waste_weight)
            add_weight_button = rootView!!.findViewById(R.id.weight_add_button)
            weight_rv = rootView!!.findViewById(R.id.cbwtf_hcf_scan_weight_rv)
            hcf_name = rootView!!.findViewById(R.id.cbwtf_hcf_scan_name_tv)
            location_tv = rootView!!.findViewById(R.id.cbwtf_hcf_scan_location_tv)
            appBarLogo = rootView!!.findViewById(R.id.cbwtf_hcf_scan_appBar_logo)
            codeTv = rootView!!.findViewById(R.id.cbwtf_hcf_scan_code_tv)
            scanButton = rootView!!.findViewById(R.id.cbwtf_hcf_scan_button)
            backButton = rootView!!.findViewById(R.id.cbwtf_hcf_scan_back_button)
            switchMaterial = rootView!!.findViewById(R.id.cbwtf_hcf_scan_appbar_switch)
            appbar_tv = rootView!!.findViewById(R.id.cbwtf_hcf_scan_appbar_tv)
            submit_button = rootView!!.findViewById(R.id.cbwtf_hcf_scan_submit_button)
            loading_ll = rootView!!.findViewById(R.id.loading_view_ll)
            captureWeighingPhotoButton = rootView!!.findViewById(R.id.capture_weighing_photo_button)
            weighingPhotoPreviewLayout = rootView!!.findViewById(R.id.weighing_photo_preview_layout)
            weighingPhotoThumbnail = rootView!!.findViewById(R.id.weighing_photo_thumbnail)
            weighingPhotoSizeTv = rootView!!.findViewById(R.id.weighing_photo_size_tv)
            weighingPhotoRetakeBtn = rootView!!.findViewById(R.id.weighing_photo_retake_btn)
            weighingPhotoRemoveBtn = rootView!!.findViewById(R.id.weighing_photo_remove_btn)

            val samplePhotoInfoLayout = rootView!!.findViewById<View>(R.id.sample_photo_info_layout)
            samplePhotoInfoLayout?.setOnClickListener {
                showSampleImageDialog("Biomedical Waste Weighing Station", SAMPLE_WEIGHING_PHOTO_URL)
            }

            val onCaptureAction = {
                if (getCameraPermission()) {
                    dispatchTakePictureIntent()
                } else {
                    showToast("Camera permission required to capture photo")
                }
            }

            captureWeighingPhotoButton!!.setOnClickListener {
                showSampleImageDialog(
                    title = "Biomedical Waste Weighing Station",
                    photoPath = SAMPLE_WEIGHING_PHOTO_URL,
                    showCaptureButton = true,
                    onCaptureClick = onCaptureAction
                )
            }

            weighingPhotoRetakeBtn!!.setOnClickListener {
                showSampleImageDialog(
                    title = "Biomedical Waste Weighing Station",
                    photoPath = SAMPLE_WEIGHING_PHOTO_URL,
                    showCaptureButton = true,
                    onCaptureClick = onCaptureAction
                )
            }

            weighingPhotoRemoveBtn!!.setOnClickListener {
                currentPhotoPath = null
                updateMainPhotoUI()
            }

            Glide.with(requireContext()).load(R.drawable.uplogogpb).into(appBarLogo!!)

            if (MSP.getInstance(requireContext()).containsData(AppStrings.currentHcfCode)) {
                codeTv!!.text = MSP.getInstance(requireContext()).getStringData(AppStrings.currentHcfCode)
                hcf_name!!.text = MSP.getInstance(requireContext()).getStringData(AppStrings.currentHcfName)
            }

            barcode(rootView!!)

            hospitalAdapter = HospitalAdapter(requireContext(), hospitalModels, this)
            weight_rv!!.layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            weight_rv!!.adapter = hospitalAdapter

            myBluetoothService = MyBluetoothService(requireContext(), this)
            bluetooth = Bluetooth(requireContext())
            myBluetoothService!!.configService()

            weight_img = rootView!!.findViewById(R.id.weighing_img)
            weight_tv = rootView!!.findViewById(R.id.weight_tv)
            weightView = rootView!!.findViewById(R.id.weight_view)
            weight_close = rootView!!.findViewById(R.id.back_button_weight)
            weight_type = rootView!!.findViewById(R.id.weight_type)

            bluetoothDevicesAdapter = BluetoothDevicesAdapter(requireContext(), bluetoothDevicesModel) { device, status ->
                onClickBluetoothDevice(device, status)
            }

            Glide.with(requireContext()).load(R.drawable.weight_scale).fitCenter().into(weight_img!!)
            weight_close!!.setOnClickListener {
                weightView!!.visibility = View.GONE
                isWeightAdded = true
            }

            backButton!!.setOnClickListener { requireActivity().finish() }

            switchMaterial!!.setOnCheckedChangeListener { _, b ->
                if (b) {
                    appbar_tv!!.text = resources.getString(R.string.auto)
                    scanMode = 1
                } else {
                    appbar_tv!!.text = resources.getString(R.string.manual)
                    scanMode = 0
                }
            }

            switchMaterial!!.isChecked = false
            appbar_tv!!.text = resources.getString(R.string.manual)
            scanMode = 0

            scanButton!!.setOnClickListener {
                if (getCameraPermission()) {
                    val scanOptions = ScanOptions()
                    scanOptions.setOrientationLocked(true)
                    scanOptions.setBarcodeImageEnabled(true)
                    scanOptions.setPrompt("Scan Waste Barcode")
                    // launcher.launch(scanOptions);
                } else {
                    AlertDialog.Builder(requireContext())
                        .setMessage("Grant camera permission to continue\nApp permissions > Camera > Allow")
                        .setPositiveButton("Setting") { _, _ ->
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            val uri = Uri.fromParts("package", requireActivity().packageName, null)
                            intent.data = uri
                            startActivity(intent)
                        }.show()
                }
            }

            add_weight_button!!.setOnClickListener {
                val code = codeTv!!.text.toString()
                val hName = hcf_name!!.text.toString()
                val wType = weight_type!!.text.toString()
                weightView!!.visibility = View.GONE

                val ww_ww = finalWeight.trim().split("\\.".toRegex()).toTypedArray()

                hospitalModels.add(HospitalModel(code, hName, wType, ww_ww[0], ww_ww[1], scannedQrCode, currentPhotoPath ?: ""))
                hospitalAdapter!!.notifyDataSetChanged()
            }

            submit_button!!.setOnClickListener {
                Log.d("TAG", "onClick: HCF Scan ")
                if (isSubmissionInProgress) return@setOnClickListener
                if (hospitalModels.isEmpty()) {
                    showToast("No waste bags added to submit")
                    return@setOnClickListener
                }
                if (currentPhotoPath.isNullOrEmpty() || !File(currentPhotoPath!!).exists()) {
                    showToast("Please capture weighing scale photo using camera first")
                    return@setOnClickListener
                }
                for (model in hospitalModels) {
                    if (model.qr_code.isNullOrEmpty() || model.qr_code.trim() == "0") {
                        showToast("Invalid or empty QR code for ${model.waste_color} bag. Please scan a valid barcode first.")
                        return@setOnClickListener
                    }
                    if (model.weighing_photo.isNullOrEmpty()) {
                        model.weighing_photo = currentPhotoPath!!
                    }
                }
                if (scanType == 0) {
                    submitFirstScan()
                } else {
                    submitRescan()
                }
            }

            hcf_reset_button!!.setOnClickListener {
                MSP.getInstance(requireContext()).removeData(AppStrings.currentHcfCode)
                codeTv!!.text = resources.getString(R.string.hcf_qr_code)
                hcf_name!!.text = resources.getString(R.string.hcf_name)
                total_bags!!.text = resources.getString(R.string._0)
                total_waste_weight!!.text = resources.getString(R.string.zero_weight)
                dataSize = 0
                hospitalModels.clear()
                hospitalAdapter!!.notifyDataSetChanged()

                if (scanType == 0) {
                    if (MSP.getInstance(requireContext()).getStringData(AppStrings.loginAs) == "cbwtf") {
                        if (MSP.getInstance(requireContext()).getStringData(AppStrings.attendance_compulsory) == "1") {
                            submit_button!!.visibility = View.GONE
                            scanButton!!.visibility = View.GONE
                            attendanceButton!!.visibility = View.VISIBLE
                            attendanceCard!!.visibility = View.VISIBLE
                            attendanceStatusTv!!.text = resources.getString(R.string.pending)
                            attendanceStatusTv!!.setTextColor(requireActivity().resources.getColor(R.color.yellow))
                            attendanceStatusTv!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_pending_actions_24, 0)
                            setTextViewDrawableColor(attendanceStatusTv!!, R.color.yellow)
                        }
                    }
                }
            }

            attendanceButton!!.setOnClickListener {
                if (getCameraPermission()) {
                    val scanOptions = ScanOptions()
                    scanOptions.setOrientationLocked(true)
                    scanOptions.setBarcodeImageEnabled(true)
                    scanOptions.setPrompt("Scan Attendance Barcode")
                    attendanceScanner.launch(scanOptions)
                } else {
                    AlertDialog.Builder(requireContext())
                        .setMessage("Grant camera permission to continue\nApp permissions > Camera > Allow")
                        .setPositiveButton("Setting") { _, _ ->
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            val uri = Uri.fromParts("package", requireActivity().packageName, null)
                            intent.data = uri
                            startActivity(intent)
                        }.show()
                }
            }

            if (scanType == 0) {
                if (MSP.getInstance(requireContext()).getStringData(AppStrings.loginAs) == "cbwtf") {
                    if (MSP.getInstance(requireContext()).getStringData(AppStrings.attendance_compulsory) == "1") {
                        submit_button!!.visibility = View.GONE
                        scanButton!!.visibility = View.GONE
                        attendanceButton!!.visibility = View.VISIBLE
                        attendanceCard!!.visibility = View.VISIBLE
                        attendanceStatusTv!!.text = resources.getString(R.string.pending)
                        attendanceStatusTv!!.setTextColor(requireActivity().resources.getColor(R.color.yellow))
                        attendanceStatusTv!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_pending_actions_24, 0)
                        setTextViewDrawableColor(attendanceStatusTv!!, R.color.yellow)
                    }
                }
            }
        }
        return rootView
    }

    var attendanceScanner: ActivityResultLauncher<ScanOptions> = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            try {
                val data = result.contents.split("&".toRegex(), 2).toTypedArray()
                val hcfCode = data[0]
                val data1 = data[1].split("/".toRegex(), 3).toTypedArray()
                val hospitalName = data1[1]
                val qrCbwtfId = data1[2]
                val data2 = data1[0].split("-".toRegex(), 2).toTypedArray()
                val qrCode = data2[0]
                val qrColor = data2[1]

                if (qrCbwtfId == MSP.getInstance(requireContext())
                        .getStringData(AppStrings.userCbwtfID)
                ) {
                    MSP.getInstance(requireContext())
                        .setStringData(AppStrings.currentHcfCode, hcfCode)
                    MSP.getInstance(requireContext())
                        .setStringData(AppStrings.currentHcfName, hospitalName)

                    hcf_name!!.text = hospitalName
                    codeTv!!.text = hcfCode

                    checkAttendance(hcfCode, hospitalName)
                } else {
                    showToast("Wrong QR Code 1")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception: ", e)
                showToast("Wrong QR Code 7")
            }
        }
    }

    fun manualWeightInput(w_color: String) {
        val manualWeightAlert = AlertDialog.Builder(requireContext()).create()
        val manualWeightView = LayoutInflater.from(requireContext()).inflate(R.layout.manual_weight_view, null, false)

        val manualWeightColor = manualWeightView.findViewById<TextView>(R.id.manual_weight_color)
        val manualWeightImage = manualWeightView.findViewById<ImageView>(R.id.manual_weight_image)
        val manualWeightKilo = manualWeightView.findViewById<EditText>(R.id.manual_weight_kilo)
        val manualWeightGram = manualWeightView.findViewById<EditText>(R.id.manual_weight_gram)
        val manualWeightAdd = manualWeightView.findViewById<MaterialButton>(R.id.manual_weight_add)

        manualWeightColor.text = w_color.uppercase()

        if (w_color.trim().equals("red", ignoreCase = true)) {
            Glide.with(requireContext()).load(R.drawable.red).into(manualWeightImage)
            manualWeightColor.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_light))
        } else if (w_color.trim().equals("blue", ignoreCase = true)) {
            Glide.with(requireContext()).load(R.drawable.blue).into(manualWeightImage)
            manualWeightColor.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_light))
        } else if (w_color.trim().equals("yellow", ignoreCase = true)) {
            Glide.with(requireContext()).load(R.drawable.yellow).into(manualWeightImage)
            manualWeightColor.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light))
        } else if (w_color.trim().equals("yellow c", ignoreCase = true)) {
            Glide.with(requireContext()).load(R.drawable.yellow).into(manualWeightImage)
            manualWeightColor.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light))
        } else if (w_color.trim().equals("white", ignoreCase = true)) {
            Glide.with(requireContext()).load(R.drawable.gray).into(manualWeightImage)
            manualWeightColor.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
        }

        manualWeightAdd.setOnClickListener {
            val code = codeTv!!.text.toString()
            val hName = hcf_name!!.text.toString()
            val wType = manualWeightColor.text.toString()

            val w_kilo = manualWeightKilo.text.toString().trim()
            val w_gram = manualWeightGram.text.toString().trim()

            if (w_kilo.isEmpty() || w_gram.isEmpty()) {
                showToast("Please fill weight fields")
                return@setOnClickListener
            }

            val d_kilo = w_kilo.toInt()
            val d_gram = w_gram.toInt()

            val decimalKilo = String.format("%03d", d_kilo)
            val decimalGram = String.format("%03d", d_gram)

            hospitalModels.add(HospitalModel(code, hName, wType, decimalKilo, decimalGram, scannedQrCode, currentPhotoPath ?: ""))
            hospitalAdapter!!.notifyDataSetChanged()
            barcodeView!!.resume()
            manualWeightAlert.dismiss()
        }

        barcodeView!!.resume()
        manualWeightAlert.window!!.setBackgroundDrawableResource(android.R.color.transparent)
        manualWeightAlert.setView(manualWeightView)
        manualWeightAlert.show()
    }

    fun getHospitalData(id: String, nameHos: String) {
        Log.d(TAG, "getHospitalData Request -> URL: ${AppStrings.hospital_data} | hospital_code: $id, nameHos: $nameHos")
        val stringRequest = object : StringRequest(Method.POST, AppStrings.hospital_data, Response.Listener { response ->
            Log.d(TAG, "getHospitalData Response -> $response")
            try {
                val jsonObject = JSONObject(response)
                if (jsonObject.get("status").toString().equals("success", ignoreCase = true)) {
                    val name = jsonObject.getJSONArray("data").getJSONObject(0).get("name").toString()
                    if (nameHos.isEmpty()) {
                        checkAttendance(id, name)
                    } else {
                        checkAttendance(id, nameHos)
                    }
                } else {
                    showToast("Wrong QR Code 5")
                }
            } catch (e: Exception) {
                Log.e(TAG, "getHospitalData Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "getHospitalData VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        }) {
            override fun getParams(): Map<String, String> {
                val map: MutableMap<String, String> = HashMap()
                map["hospital_code"] = id
                return map
            }
        }
        VolleySingleton.getInstance(rootView!!.context).addToRequestQueue(stringRequest)
    }

    fun getCameraPermission(): Boolean {
        Dexter.withContext(requireContext()).withPermission(Manifest.permission.CAMERA).withListener(object : PermissionListener {
            override fun onPermissionGranted(permissionGrantedResponse: PermissionGrantedResponse) {
                isCameraPermissionGranted = true
            }

            override fun onPermissionDenied(permissionDeniedResponse: PermissionDeniedResponse) {
                isCameraPermissionGranted = false
            }

            override fun onPermissionRationaleShouldBeShown(permissionRequest: PermissionRequest?, permissionToken: PermissionToken?) {
                permissionToken?.continuePermissionRequest()
            }
        }).check()

        return isCameraPermissionGranted
    }

    fun checkLocationPermission() {
        val context = context ?: return
        Dexter.withContext(context).withPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).withListener(object : MultiplePermissionsListener {
            override fun onPermissionsChecked(multiplePermissionsReport: MultiplePermissionsReport) {
                // Dexter may deliver the result after this fragment has been removed.
                if (!isAdded || view == null) return
                if (multiplePermissionsReport.areAllPermissionsGranted()) {
                    checkLocationSetting()
                } else {
                    AlertDialog.Builder(context)
                        .setMessage("Grant location permission to continue\nApp permissions > Location > Allow")
                        .setPositiveButton("Setting") { _, _ ->
                            if (!isAdded) return@setPositiveButton
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            val uri = Uri.fromParts("package", requireActivity().packageName, null)
                            intent.data = uri
                            startActivity(intent)
                        }.show()
                }
            }

            override fun onPermissionRationaleShouldBeShown(list: MutableList<PermissionRequest>?, permissionToken: PermissionToken?) {
                permissionToken?.continuePermissionRequest()
            }
        }).check()
    }

    @SuppressLint("MissingPermission")
    fun checkLocationSetting() {
        val context = context ?: return
        if (!isAdded || view == null) return
        val locationRequest = LocationRequest.create()
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = (30 * 1000).toLong()
        locationRequest.fastestInterval = (5 * 1000).toLong()

        val builder = LocationSettingsRequest.Builder().addLocationRequest(locationRequest)
        builder.setAlwaysShow(true)

        val task = LocationServices.getSettingsClient(context).checkLocationSettings(builder.build())

        task.addOnCompleteListener { task1 ->
            if (!isAdded || view == null) return@addOnCompleteListener
            try {
                task1.getResult(ApiException::class.java)
                isLocationGranted = true
                fusedLocationProviderClient!!.getCurrentLocation(LocationRequest.PRIORITY_HIGH_ACCURACY, object : CancellationToken() {
                    override fun isCancellationRequested(): Boolean {
                        return false
                    }

                    override fun onCanceledRequested(onTokenCanceledListener: OnTokenCanceledListener): CancellationToken {
                        return this
                    }
                }).addOnSuccessListener { location ->
                    if (!isAdded || view == null) return@addOnSuccessListener
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                        Log.d("LocationCheck", "Fetched location: Lat=$latitude, Long=$longitude")
                        try {
                            val addresses = geocoder!!.getFromLocation(latitude, longitude, 5)
                            if (addresses != null && addresses.isNotEmpty()) {
                                location_tv!!.text = addresses[0].getAddressLine(0)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Exception: ", e)
                        }
                    }
                }
            } catch (exception: ApiException) {
                when (exception.statusCode) {
                    LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> try {
                        val resolvable = exception as ResolvableApiException
                        resolvable.startResolutionForResult(requireActivity(), 1000)
                    } catch (e: Exception) {
                        Log.e(TAG, "ClassCastException: ", e)
                    }
                    LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> { }
                }
            }
        }
    }

    private fun getBluetoothPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    fun getBluetoothDevices() {
        val reqPermissions = getBluetoothPermissions()
        val allGranted = reqPermissions.all { permission ->
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            showBluetoothDevicesDialog()
        } else {
            Dexter.withContext(requireContext())
                .withPermissions(*reqPermissions)
                .withListener(object : MultiplePermissionsListener {
                    override fun onPermissionsChecked(multiplePermissionsReport: MultiplePermissionsReport) {
                        if (multiplePermissionsReport.areAllPermissionsGranted()) {
                            showBluetoothDevicesDialog()
                        } else {
                            showToast("Bluetooth permissions are required to scan for devices")
                        }
                    }

                    override fun onPermissionRationaleShouldBeShown(
                        list: MutableList<PermissionRequest>?,
                        permissionToken: PermissionToken?
                    ) {
                        permissionToken?.continuePermissionRequest()
                    }
                }).check()
        }
    }

    @SuppressLint("MissingPermission")
    private fun showBluetoothDevicesDialog() {
        try {
            bluetoothDevicesModel.clear()
            bluetooth!!.onStart()

            val bluetoothDevices = bluetooth!!.pairedDevices ?: emptyList()
            alertDialog = AlertDialog.Builder(requireContext()).create()

            val bl_view = LayoutInflater.from(requireContext()).inflate(R.layout.blutooth_view, null, false)
            val closeAlert = bl_view.findViewById<ImageView>(R.id.alert_dismiss)
            blRv = bl_view.findViewById(R.id.bluetooth_devices_rv)

            alertDialog!!.setView(bl_view)
            alertDialog!!.setCancelable(false)

            blRv!!.layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            blRv!!.adapter = bluetoothDevicesAdapter

            closeAlert.setOnClickListener {
                barcodeView!!.resume()
                alertDialog!!.dismiss()
            }

            alertDialog!!.show()

            for (i in bluetoothDevices.indices) {
                bluetoothDevicesModel.add(BluetoothDevicesModel(bluetoothDevices[i], 1))
            }
            bluetoothDevicesAdapter!!.notifyDataSetChanged()

            statusCheck()
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException in showBluetoothDevicesDialog", e)
            showToast("Bluetooth permission required: ${e.localizedMessage}")
        } catch (e: Exception) {
            Log.e(TAG, "Exception in showBluetoothDevicesDialog", e)
        }
    }

    override fun getDevices(device: BluetoothDevice) {
        bluetoothDevicesModel.add(BluetoothDevicesModel(device, 0))
        bluetoothDevicesAdapter!!.notifyDataSetChanged()
    }

    override fun getData(data: String) {
        Log.d("TAG", "getData: $data")
        finalWeight = data
        weight_tv!!.text = data
        if (isWeightAdded == true) {
            isWeightAdded = false
            if (weight_tv!!.text.toString().trim() != "0") {
                Handler(Looper.getMainLooper()).postDelayed({
                    Log.d("TAG", "Checking isFirstScanHCF before addWeightAuto: $isFirstScanHCF")
                    if (isFirstScanHCF == false) {
                        addWeightAuto()
                    } else {
                        Log.d("TAG", "isFirstScanHCF is true, skipping addWeightAuto.")
                    }
                }, 1000)
            }
        }
    }

    override fun connectionStatus(bluetoothStatus: BluetoothStatus) {
        if (bluetoothStatus == BluetoothStatus.CONNECTING) {
            loading_ll!!.visibility = View.VISIBLE
        } else if (bluetoothStatus == BluetoothStatus.CONNECTED) {
            bluetoothConnected = true
            loading_ll!!.visibility = View.GONE
            MSP.getInstance(requireContext()).setStringData(AppStrings.bluetoothConnection, "1")
        } else {
            bluetoothConnected = false
        }
    }

    fun statusCheck() {
        try {
            val manager = requireActivity().getSystemService(Context.LOCATION_SERVICE) as LocationManager
            if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                buildAlertMessageNoGps()
            } else {
                if (bluetooth!!.isEnabled) {
                    bluetooth!!.onStop()
                    myBluetoothService!!.startScanService()
                } else {
                    bluetooth!!.enable()
                    bluetooth!!.onStop()
                    myBluetoothService!!.startScanService()
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException in statusCheck", e)
            showToast("Bluetooth permission required: ${e.localizedMessage}")
        } catch (e: Exception) {
            Log.e(TAG, "Exception in statusCheck", e)
        }
    }

    private fun buildAlertMessageNoGps() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setMessage("Enable GPS")
            .setCancelable(false)
            .setPositiveButton("Yes") { _, _ -> startActivity(newIntentForLocationSource()) }
        val alert = builder.create()
        alert.show()
        alert.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(ContextCompat.getColor(requireContext(), R.color.app_color_dark))
    }

    private fun newIntentForLocationSource(): Intent {
        return Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    }

    override fun updateUI() {
        var countBags = 0
        var countWeight = 000.000

        if (hospitalModels.isNotEmpty()) {
            for (hm in hospitalModels) {
                countBags++
                val weightData = hm.waste_weight.trim() + "." + hm.waste_weight_g.trim()
                countWeight += weightData.toDouble()
            }
            empty_tv!!.visibility = View.GONE
        } else {
            countWeight = 0.0
            countBags = 0
            empty_tv!!.visibility = View.VISIBLE
        }

        total_bags!!.text = countBags.toString()
        total_waste_weight!!.text = DecimalFormat("000.000").format(countWeight)
    }

    fun getQRData(url: String) {
        Log.d(TAG, "getQRData Request -> URL: $url")
        val request = StringRequest(Request.Method.POST, url, Response.Listener { response ->
            Log.d(TAG, "getQRData Response -> URL: $url | Response: $response")
            try {
                val jsonObject = JSONObject(response)
                if (jsonObject.get("status").toString().equals("success", ignoreCase = true)) {
                    reportsModels.clear()
                    val size = jsonObject.getJSONArray("data").length()
                    for (i in 0 until size) {
                        val jsonObject1 = jsonObject.getJSONArray("data").getJSONObject(i)
                        val model = ReportsModel()
                        model.qrId = jsonObject1.get("qr_id").toString()
                        model.type = jsonObject1.get("type").toString()
                        reportsModels.add(model)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "getQRData Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "getQRData VolleyError -> URL: $url | Error: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        })

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request)
    }

    fun getOtp(otp_value: String, dialog: AlertDialog, errorText: TextView, mOtpView: OtpView, h_cOde: String) {
        val dateStr = DateFormat.format("yyyy-MM-dd", Date().time).toString()
        Log.d(TAG, "getOtp Request -> URL: ${AppStrings.get_otp} | hcf_code: $h_cOde | otp: $otp_value | date: $dateStr")
        val otpRequest = object : StringRequest(Method.POST, AppStrings.get_otp, Response.Listener { response ->
            Log.d(TAG, "getOtp Response -> $response")
            try {
                val otpObject = JSONObject(response)
                if (otpObject.get("status").toString().equals("success", ignoreCase = true)) {
                    dialog.dismiss()
                    val otp = otpObject.getJSONArray("data").getJSONObject(0).get("otp").toString()
                    MSP.getInstance(requireContext()).setStringData(h_cOde, otp)
                    markAttendance(h_cOde)
                } else {
                    dialog.dismiss()
                    dialog.show()
                    errorText.text = resources.getString(R.string.wrong_otp)
                    mOtpView.setText("")
                }
            } catch (e: Exception) {
                Log.e(TAG, "getOtp Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "getOtp VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        }) {
            override fun getParams(): Map<String, String> {
                val otp: MutableMap<String, String> = HashMap()
                otp["hcf_code"] = h_cOde
                otp["otp"] = otp_value
                otp["date"] = dateStr
                return otp
            }
        }
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(otpRequest)
    }

    fun checkAttendance(mHospitalCode: String, hos_name: String) {
        val dateStr = DateFormat.format("yyyy-MM-dd", Date().time).toString()
        val opId = MSP.getInstance(requireContext()).getStringData(AppStrings.userID)
        Log.d(TAG, "checkAttendance Request -> URL: ${AppStrings.check_attendance} | hcf_code: $mHospitalCode | operator_id: $opId | date: $dateStr")
        val checkAttendanceRequest = object : StringRequest(Method.POST, AppStrings.check_attendance, Response.Listener { response ->
            Log.d(TAG, "checkAttendance Response -> $response")
            try {
                val otpObject = JSONObject(response)
                if (otpObject.get("status").toString().equals("success", ignoreCase = true)) {
                    submit_button!!.visibility = View.VISIBLE
                    scanButton!!.visibility = View.VISIBLE
                    attendanceButton!!.visibility = View.GONE
                    attendanceCard!!.visibility = View.VISIBLE
                    attendanceStatusTv!!.text = resources.getString(R.string.done)
                    attendanceStatusTv!!.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                    attendanceStatusTv!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_check_24, 0)
                    setTextViewDrawableColor(attendanceStatusTv!!, R.color.green)
                } else {
                    val otpAlertDialog = AlertDialog.Builder(requireContext()).create()
                    val otpView = LayoutInflater.from(requireContext()).inflate(R.layout.otp_view, null, false)
                    otpAlertDialog.setView(otpView)
                    val mOtp = otpView.findViewById<OtpView>(R.id.otp_view)
                    val otpButton = otpView.findViewById<MaterialButton>(R.id.otp_submit)
                    val otpName = otpView.findViewById<TextView>(R.id.otp_name)
                    val otpError = otpView.findViewById<TextView>(R.id.otp_error)
                    otpName.text = hos_name
                    otpAlertDialog.setOnDismissListener {
                        if (loading_ll != null) loading_ll!!.visibility = View.GONE
                    }
                    mOtp.setOtpCompletionListener { otp ->
                        otpButton.setOnClickListener {
                            otpError.text = ""
                            getOtp(otp, otpAlertDialog, otpError, mOtp, mHospitalCode)
                        }
                    }
                    otpAlertDialog.window!!.setBackgroundDrawableResource(android.R.color.transparent)
                    otpAlertDialog.show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "checkAttendance Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "checkAttendance VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        }) {
            override fun getParams(): Map<String, String> {
                val param: MutableMap<String, String> = HashMap()
                param["hcf_code"] = mHospitalCode
                param["operator_id"] = opId
                param["date"] = dateStr
                return param
            }
        }
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(checkAttendanceRequest)
    }

    fun markAttendance(mHospitalCode: String) {
        val dateStr = DateFormat.format("yyyy-MM-dd", Date().time).toString()
        val opId = MSP.getInstance(requireContext()).getStringData(AppStrings.userID)
        val cbwtfId = MSP.getInstance(requireContext()).getStringData(AppStrings.userCbwtfID)
        val latLong = "$latitude,$longitude"
        Log.d(TAG, "markAttendance Request -> URL: ${AppStrings.mark_attendance} | hcf_code: $mHospitalCode | operator_id: $opId | cbwtf_id: $cbwtfId | date: $dateStr | lat_long: $latLong")
        val markAttendanceRequest = object : StringRequest(Method.POST, AppStrings.mark_attendance, Response.Listener { response ->
            Log.d(TAG, "markAttendance Response -> $response")
            try {
                val otpObject = JSONObject(response)
                if (otpObject.get("status").toString().equals("success", ignoreCase = true)) {
                    submit_button!!.visibility = View.VISIBLE
                    scanButton!!.visibility = View.VISIBLE
                    attendanceButton!!.visibility = View.GONE
                    attendanceCard!!.visibility = View.VISIBLE
                    attendanceStatusTv!!.text = resources.getString(R.string.done)
                    attendanceStatusTv!!.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                    attendanceStatusTv!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_check_24, 0)
                    setTextViewDrawableColor(attendanceStatusTv!!, R.color.green)
                }
            } catch (e: Exception) {
                Log.e(TAG, "markAttendance Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "markAttendance VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        }) {
            override fun getParams(): Map<String, String> {
                val param: MutableMap<String, String> = HashMap()
                param["hcf_code"] = mHospitalCode
                param["operator_id"] = opId
                param["cbwtf_id"] = cbwtfId
                param["date"] = dateStr
                param["lat_long"] = latLong
                return param
            }
        }
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(markAttendanceRequest)
    }

    private fun setTextViewDrawableColor(textView: TextView, color: Int) {
        for (drawable in textView.compoundDrawables) {
            if (drawable != null) {
                drawable.colorFilter = PorterDuffColorFilter(ContextCompat.getColor(textView.context, color), PorterDuff.Mode.SRC_IN)
            }
        }
    }

    private fun updateHospitalLocationForOnce(mHospitalCode: String) {
        val latLong = "$latitude,$longitude"
        Log.d(TAG, "updateHospitalLocationForOnce Request -> URL: ${AppStrings.set_hospital_location} | hcf_code: $mHospitalCode | lat_long: $latLong")
        val markAttendanceRequest = object : StringRequest(Method.POST, AppStrings.set_hospital_location, Response.Listener { response ->
            Log.d(TAG, "updateHospitalLocationForOnce Response -> $response")
            try {
                val otpObject = JSONObject(response)
                if (otpObject.get("status").toString().equals("success", ignoreCase = true)) {
                    Log.d(TAG,"Success")
                }
            } catch (e: Exception) {
                Log.e(TAG, "updateHospitalLocationForOnce Exception: ", e)
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "updateHospitalLocationForOnce VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
        }) {
            override fun getParams(): Map<String, String> {
                val param: MutableMap<String, String> = HashMap()
                param["hcf_code"] = mHospitalCode
                param["lat_long"] = latLong
                return param
            }
        }
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(markAttendanceRequest)
    }

    private fun barcode(view: View) {
        barcodeView = view.findViewById(R.id.barcode_scanner)

        val settings = CameraSettings()
        settings.isContinuousFocusEnabled = true
        barcodeView!!.cameraSettings = settings

        val formats: Collection<BarcodeFormat> = Arrays.asList(BarcodeFormat.QR_CODE, BarcodeFormat.CODE_39)
        barcodeView!!.barcodeView.decoderFactory = DefaultDecoderFactory(formats)
        barcodeView!!.initializeFromIntent(requireActivity().intent)
        barcodeView!!.decodeContinuous(callback)

        beepManager = BeepManager(requireActivity())
    }

    override fun onResume() {
        super.onResume()
        if (barcodeView != null) {
            barcodeView!!.resume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (barcodeView != null) {
            barcodeView!!.pause()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("KEY_CURRENT_PHOTO_PATH", currentPhotoPath)
    }

    interface RescanCallback {
        fun onResult(qrAlreadyScanned: Boolean, qrSwitch: Boolean, data: JSONObject)
    }

    private val callback: BarcodeCallback = object : BarcodeCallback {
        override fun barcodeResult(result: BarcodeResult) {
            if (result.text == null || result.text == lastText) {
                return
            }

            lastText = result.text

            CrashlyticsHelper.log("Barcode scanned: $lastText")
            CrashlyticsHelper.setKey("last_scanned_qr", lastText ?: "")
            CrashlyticsHelper.setKey("scan_type", scanType)
            CrashlyticsHelper.setKey("scan_mode", if (scanMode == 0) "manual" else "auto")
            CrashlyticsHelper.setKey("bluetooth_connected", bluetoothConnected)

            barcodeView!!.pause()
            isWeightAdded = true
            beepManager!!.playBeepSoundAndVibrate()

            try {
                val data = lastText!!.split("&".toRegex(), 2).toTypedArray()
                val hcfCode = data[0]
                val data1 = data[1].split("/".toRegex(), 3).toTypedArray()
                val hospitalName = data1[1]
                val qrCbwtfId = data1[2]
                val data2 = data1[0].split("-".toRegex(), 2).toTypedArray()
                val qrCode = data2[0]
                val qrColor = data2[1]

                Log.d(TAG, "Barcode Scanned -> Raw: $lastText | scanType: $scanType | scanMode: $scanMode")
                Log.d(TAG, "Barcode Parsed -> hcfCode: $hcfCode | hospitalName: $hospitalName | scannedQrCode: $qrCode | qrColor: $qrColor | qrCbwtfId: $qrCbwtfId")

                scannedQrCode = qrCode
                scannedHcfCode = hcfCode

                var qrAlreadyScanned = false
                val qrSwitch = false

                if (scanType == 0) {
                    if (MSP.getInstance(requireContext()).getStringData(AppStrings.loginAs) == "hcf") {
                        if (hcfCode != MSP.getInstance(requireContext()).getStringData(AppStrings.userID)) {
                            qrAlreadyScanned = true
                        }
                        for (rm in reportsModels) {
                            if (rm.qrId.equals(scannedQrCode, ignoreCase = true)) {
                                qrAlreadyScanned = true
                                break
                            }
                        }
                    } else {
                        for (rm in reportsModels) {
                            if (rm.qrId.equals(scannedQrCode, ignoreCase = true) && rm.type == "waste") {
                                qrAlreadyScanned = true
                                break
                            }
                        }
                    }
                    finalizeScanLogic(qrAlreadyScanned, qrSwitch, hcfCode, hospitalName, qrColor, qrCbwtfId)
                } else {
                    qrAlreadyScanned = true
                    var foundInReports = false
                    for (rm in reportsModels) {
                        if (rm.qrId.equals(scannedQrCode, ignoreCase = true) && rm.type == "waste") {
                            foundInReports = true
                            break
                        }
                    }

                    if (foundInReports) {
                        getRescanObjectData(scannedQrCode, object : RescanCallback {
                            override fun onResult(qrAlreadyScanned: Boolean, qrSwitch: Boolean, data: JSONObject) {
                                val hCode = data.optString("hospital_code", hcfCode)
                                val hName = data.optString("name", hospitalName)
                                val qCol = data.optString("color_type_hcf", qrColor)
                                finalizeScanLogic(qrAlreadyScanned, qrSwitch, hCode, hName, qCol, qrCbwtfId)
                            }
                        })
                    } else {
                        finalizeScanLogic(qrAlreadyScanned, qrSwitch, hcfCode, hospitalName, qrColor, qrCbwtfId)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                barcodeView!!.resume()
                Log.d(TAG, "error " + e.message)
                isFirstScanHCF = true
                showToast("Wrong QR Code Sticker OR Check For Near By Device permission")
            }
        }

        private fun finalizeScanLogic(qrAlreadyScanned: Boolean, qrSwitch: Boolean, hcfCode: String, hospitalName: String, qrColor: String, qrCbwtfId: String) {
            var finalQrAlreadyScanned = qrAlreadyScanned
            var finalQrSwitch = qrSwitch

            if (qrCbwtfId != MSP.getInstance(requireContext()).getStringData(AppStrings.userCbwtfID)) {
                finalQrAlreadyScanned = true
            }

            for (hmh in hospitalModels) {
                if (hmh.qr_code.equals(scannedQrCode, ignoreCase = true)) {
                    finalQrAlreadyScanned = true
                    finalQrSwitch = true
                    break
                }
            }

            if (!finalQrAlreadyScanned) {
                if (!MSP.getInstance(requireContext()).containsData(AppStrings.currentHcfCode)) {
                    MSP.getInstance(requireContext()).setStringData(AppStrings.currentHcfCode, hcfCode)
                    MSP.getInstance(requireContext()).setStringData(AppStrings.currentHcfName, hospitalName)
                    hcf_name!!.text = hospitalName
                    weight_hcf_name!!.text = hospitalName
                    codeTv!!.text = hcfCode
                    weight_type!!.text = qrColor.uppercase()
                    if (scanMode == 0) {
                        manualWeightInput(qrColor)
                    } else if (scanMode == 1) {
                        if (bluetoothConnected) {
                            weightView!!.visibility = View.VISIBLE
                        } else {
                            getBluetoothDevices()
                        }
                    }
                } else if (MSP.getInstance(requireContext()).containsData(AppStrings.currentHcfCode)) {
                    hcf_name!!.text = hospitalName
                    weight_hcf_name!!.text = hospitalName
                    codeTv!!.text = hcfCode
                    weight_type!!.text = qrColor.uppercase()
                    if (scanMode == 0) {
                        manualWeightInput(qrColor)
                    } else if (scanMode == 1) {
                        if (bluetoothConnected) {
                            weightView!!.visibility = View.VISIBLE
                        } else {
                            getBluetoothDevices()
                        }
                    }
                } else {
                    showToast("Reset HCF Code to scan other HCF", Toast.LENGTH_LONG)
                }

                if (qrColor.trim().equals("red", ignoreCase = true)) {
                    Glide.with(requireContext()).load(R.drawable.red).into(weight_type_img!!)
                    weight_type!!.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_light))
                } else if (qrColor.trim().equals("blue", ignoreCase = true)) {
                    Glide.with(requireContext()).load(R.drawable.blue).into(weight_type_img!!)
                    weight_type!!.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_light))
                } else if (qrColor.trim().equals("yellow", ignoreCase = true)) {
                    Glide.with(requireContext()).load(R.drawable.yellow).into(weight_type_img!!)
                    weight_type!!.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light))
                } else if (qrColor.trim().equals("yellow c", ignoreCase = true)) {
                    Glide.with(requireContext()).load(R.drawable.yellow).into(weight_type_img!!)
                    weight_type!!.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light))
                } else if (qrColor.trim().equals("white", ignoreCase = true)) {
                    Glide.with(requireContext()).load(R.drawable.gray).into(weight_type_img!!)
                    weight_type!!.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
                }

                isFirstScanHCF = false
            } else {
                Log.d("TAG", "barcodeResult: $scanType")
                if (scanType == 0) {
                    barcodeView!!.resume()
                    showToast("Already Scanned Or Wrong QR")
                } else {
                    if (!finalQrSwitch && scanType != 0) {
                        barcodeView!!.resume()
                        isFirstScanHCF = true
                        Log.d("TAG", "barcodeResult:First scan hcf ")
                        showToast("First scan hcf")
                    } else {
                        barcodeView!!.resume()
                        Log.e("ELSE", "Already Scanned Or Processed (Status: qrSwitch=$finalQrSwitch, qrAlreadyScanned=$finalQrAlreadyScanned)")
                        showToast("Already Scanned Or Wrong QR OR Check For Near By Device permission")
                    }
                }
            }

            updateHospitalLocationForOnce(hcfCode)
        }

        override fun possibleResultPoints(resultPoints: List<ResultPoint>) {}
    }

    @SuppressLint("MissingPermission")
    override fun onClickBluetoothDevice(bluetoothDevice: BluetoothDevice, status: Int) {
        try {
            if (bluetoothDevice.bondState == BluetoothDevice.BOND_NONE) {
                bluetoothDevice.createBond()
            } else {
                myBluetoothService!!.startDisconnectService()
                myBluetoothService!!.connectDevice(bluetoothDevice)

                weightView!!.visibility = View.VISIBLE
                alertDialog!!.dismiss()

                bluetoothConnected = true
                MSP.getInstance(requireContext()).setStringData(AppStrings.bluetoothConnection, "1")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException in onClickBluetoothDevice", e)
            showToast("Bluetooth permission required: ${e.localizedMessage}")
        }
    }

    private fun showToast(message: String) {
        if (isAdded && context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showToast(message: String, duration: Int) {
        if (isAdded && context != null) {
            Toast.makeText(context, message, duration).show()
        }
    }

    private fun addWeightAuto() {
        val code = codeTv!!.text.toString().trim()
        val hName = hcf_name!!.text.toString().trim()
        val wType = weight_type!!.text.toString().trim()
        weightView!!.visibility = View.GONE

        if (finalWeight == null || finalWeight.trim().isEmpty()) {
            Log.d("TAG", "Final weight is empty, skipping addition.")
            return
        }

        val ww_ww = finalWeight.trim().split("\\.".toRegex()).toTypedArray()

        if (ww_ww.size < 2) {
            Log.d("TAG", "Invalid weight format. Skipping.")
            return
        }

        var qrExistsInReports = false
        for (report in reportsModels) {
            if (report.qrId.equals(scannedQrCode, ignoreCase = true)) {
                qrExistsInReports = true
                break
            }
        }

        var qrExistsInHospitals = false
        for (model in hospitalModels) {
            if (model.qr_code.equals(scannedQrCode, ignoreCase = true)) {
                qrExistsInHospitals = true
                break
            }
        }

        if (scanType == 0) {
            if (MSP.getInstance(requireContext()).getStringData(AppStrings.loginAs) == "hcf") {
                if (scannedHcfCode == null || MSP.getInstance(requireContext()).getStringData(AppStrings.hcfCode) == null || !scannedHcfCode.equals(MSP.getInstance(requireContext()).getStringData(AppStrings.hcfCode), ignoreCase = true)) {
                    showToast("Invalid Hospital ")
                    barcodeView!!.resume()
                    return
                } else {
                    if (qrExistsInReports || qrExistsInHospitals) {
                        Log.d("TAG", "Duplicate QR code detected. Not adding.")
                        showToast("Duplicate QR Code! Not Added.")
                        return
                    } else {
                        hospitalModels.add(HospitalModel(code, hName, wType, ww_ww[0], ww_ww[1], scannedQrCode, currentPhotoPath ?: ""))
                        hospitalAdapter!!.notifyDataSetChanged()
                        isFirstScanHCF = false
                        isWeightAdded = false
                        weight_tv!!.text = "0"
                        barcodeView!!.resume()
                    }
                }
            } else {
                if (qrExistsInReports || qrExistsInHospitals) {
                    Log.d("TAG", "Duplicate QR code detected. Not adding.")
                    showToast("Duplicate QR Code! Not Added.")
                    return
                } else {
                    hospitalModels.add(HospitalModel(code, hName, wType, ww_ww[0], ww_ww[1], scannedQrCode, currentPhotoPath ?: ""))
                    hospitalAdapter!!.notifyDataSetChanged()
                    isFirstScanHCF = false
                    isWeightAdded = false
                    weight_tv!!.text = "0"
                    barcodeView!!.resume()
                }
            }
        } else {
            if (qrExistsInHospitals) {
                showToast("Duplicate QR Code! Not Added.")
                return
            } else {
                hospitalModels.add(HospitalModel(code, hName, wType, ww_ww[0], ww_ww[1], scannedQrCode))
                hospitalAdapter!!.notifyDataSetChanged()
                isFirstScanHCF = false
                isWeightAdded = false
                weight_tv!!.text = "0"
                barcodeView!!.resume()
            }
        }
        Log.d("TAG", "Adding new QR code to hospitalModels.")
    }

    fun getRescanObjectData(qrcode: String, callback: RescanCallback) {
        Log.d(TAG, "getRescanObjectData Request -> URL: ${AppStrings.get_qr_data} | qr_code: $qrcode")
        val request = object : StringRequest(Method.POST, AppStrings.get_qr_data, Response.Listener { response ->
            Log.d(TAG, "getRescanObjectData Response -> $response")
            try {
                val jsonObject = JSONObject(response)
                if (jsonObject.get("status").toString().equals("success", ignoreCase = true)) {
                    val data = jsonObject.getJSONObject("data")
                    val cbwtfWeight = data.optString("cbwtf_weight")
                    val hcfWeight = data.optString("hcf_weight")

                    var qrSwitch = false
                    var qrAlreadyScanned = true

                    if (hcfWeight != null && hcfWeight != "0" && hcfWeight != "0.0" && hcfWeight != "0.00" && hcfWeight != "0.000") {
                        qrSwitch = true
                    }
                    if (cbwtfWeight != null && (cbwtfWeight == "0" || cbwtfWeight == "0.0" || cbwtfWeight == "0.00" || cbwtfWeight == "0.000")) {
                        qrAlreadyScanned = false
                    }

                    Log.d(TAG, "getRescanObjectData Parsed -> qrAlreadyScanned: $qrAlreadyScanned, qrSwitch: $qrSwitch, cbwtfWeight: $cbwtfWeight, hcfWeight: $hcfWeight")
                    callback.onResult(qrAlreadyScanned, qrSwitch, data)
                } else {
                    showToast("QR Data Not Found")
                    barcodeView!!.resume()
                }
            } catch (e: Exception) {
                Log.e(TAG, "getRescanObjectData Exception: ", e)
                barcodeView!!.resume()
            }
        }, Response.ErrorListener { error ->
            Log.e(TAG, "getRescanObjectData VolleyError: ${error.message}", error)
            VolleySingleton.logVolleyError("CbwtfHcfScanFragment", error)
            barcodeView!!.resume()
        }) {
            override fun getParams(): Map<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["qr_code"] = qrcode
                return params
            }
        }
        VolleySingleton.getInstance(requireContext()).addToRequestQueue(request)
    }

    private fun preloadSamplePhoto() {
        if (isAdded && context != null) {
            Glide.with(requireContext())
                .load(SAMPLE_WEIGHING_PHOTO_URL)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .priority(Priority.HIGH)
                .preload()
        }
    }

    private fun showSampleImageDialog(
        title: String,
        photoPath: String,
        showCaptureButton: Boolean = false,
        onCaptureClick: (() -> Unit)? = null
    ) {
        if (photoPath.isEmpty() || !isAdded) return

        val fullUrl = if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            photoPath
        } else {
            var baseUrl = AppStrings.site_url
            if (!baseUrl.endsWith("/")) baseUrl += "/"
            val cleanPath = if (photoPath.startsWith("/")) photoPath.substring(1) else photoPath
            baseUrl + cleanPath
        }

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_image_viewer, null)
        view.clipToOutline = true

        val dialog = Dialog(requireContext())
        dialog.setContentView(view)

        if (dialog.window != null) {
            val displayMetrics = resources.displayMetrics
            val width = (displayMetrics.widthPixels * 0.90).toInt()
            val height = (displayMetrics.heightPixels * 0.70).toInt()
            dialog.window!!.setLayout(width, height)
            dialog.window!!.setBackgroundDrawableResource(android.R.color.transparent)
        }

        val titleTv = view.findViewById<TextView>(R.id.dialog_image_title)
        val imageView = view.findViewById<ImageView>(R.id.dialog_image_view)
        val closeBtn = view.findViewById<ImageView>(R.id.dialog_image_close)
        val progressBar = view.findViewById<ProgressBar>(R.id.dialog_image_progress)
        val captureBtn = view.findViewById<MaterialButton>(R.id.dialog_capture_button)

        titleTv.text = title

        if (progressBar != null) {
            progressBar.visibility = View.VISIBLE
        }

        // Initially hide capture button while loading
        captureBtn?.visibility = View.GONE
        if (showCaptureButton && captureBtn != null) {
            captureBtn.setOnClickListener {
                dialog.dismiss()
                onCaptureClick?.invoke()
            }
        }

        Glide.with(requireContext())
            .load(fullUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .priority(Priority.IMMEDIATE)
            .dontAnimate()
            .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                override fun onLoadFailed(
                    e: com.bumptech.glide.load.engine.GlideException?,
                    model: Any?,
                    target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                    isFirstResource: Boolean
                ): Boolean {
                    progressBar?.visibility = View.GONE
                    return false
                }

                override fun onResourceReady(
                    resource: android.graphics.drawable.Drawable,
                    model: Any?,
                    target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                    dataSource: com.bumptech.glide.load.DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    progressBar?.visibility = View.GONE
                    if (showCaptureButton) {
                        captureBtn?.visibility = View.VISIBLE
                    }
                    return false
                }
            })
            .into(imageView)

        closeBtn.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    companion object {
        private const val TAG = "CbwtfHcfScanFragment"
        private const val SAMPLE_WEIGHING_PHOTO_URL = "http://staging16.dgmhup.in/images/Biomedical%20Waste%20Weighing%20Station.png"
    }
}

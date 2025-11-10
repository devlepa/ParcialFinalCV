package com.example.parcialfinal3;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceView;
import android.widget.Toast;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.JavaCameraView;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity implements CameraBridgeViewBase.CvCameraViewListener2 {

    private static final String TAG = "OpenCV";
    private static final int CAMERA_PERMISSION_CODE = 100;
    private JavaCameraView mOpenCvCameraView;
    private CascadeClassifier faceDetector;
    private Mat mRgba;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mOpenCvCameraView = findViewById(R.id.camera_view);
        mOpenCvCameraView.setVisibility(SurfaceView.VISIBLE);
        mOpenCvCameraView.setCvCameraViewListener(this);

        verificarPermisos();
    }

    private void verificarPermisos() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            Log.i(TAG, "Solicitando permiso de cámara...");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            Log.i(TAG, "Permiso de cámara concedido.");
            inicializarOpenCV();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso concedido ✅", Toast.LENGTH_SHORT).show();
                inicializarOpenCV();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado ❌", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void inicializarOpenCV() {
        try {
            System.loadLibrary("opencv_java4");
            Log.i(TAG, "✅ Librería opencv_java4 cargada correctamente.");

            cargarClasificador();
            mOpenCvCameraView.enableView();
            Toast.makeText(this, "Cámara iniciada ✅", Toast.LENGTH_SHORT).show();
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "❌ Error al cargar OpenCV: " + e.getMessage());
            Toast.makeText(this, "Error al cargar OpenCV", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error general: " + e.getMessage());
        }
    }

    private void cargarClasificador() {
        try {
            InputStream is = getResources().openRawResource(R.raw.haarcascade_frontalface_default);
            File cascadeDir = getDir("cascade", MODE_PRIVATE);
            File cascadeFile = new File(cascadeDir, "haarcascade_frontalface_default.xml");
            FileOutputStream os = new FileOutputStream(cascadeFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            is.close();
            os.close();

            faceDetector = new CascadeClassifier(cascadeFile.getAbsolutePath());
            Log.i(TAG, "✅ Clasificador cargado desde: " + cascadeFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "❌ Error al cargar clasificador: " + e.getMessage());
        }
    }

    @Override
    public void onCameraViewStarted(int width, int height) {
        mRgba = new Mat();
    }

    @Override
    public void onCameraViewStopped() {
        if (mRgba != null)
            mRgba.release();
    }

    @Override
    public Mat onCameraFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
        mRgba = inputFrame.rgba();

        if (faceDetector != null) {
            MatOfRect rostros = new MatOfRect();
            faceDetector.detectMultiScale(mRgba, rostros, 1.1, 4, 2,
                    new Size(100, 100), new Size());

            for (Rect rect : rostros.toArray()) {
                Imgproc.rectangle(mRgba, rect.tl(), rect.br(), new Scalar(0, 255, 0, 255), 3);
            }
        }

        Core.flip(mRgba, mRgba, 1); // Efecto espejo
        return mRgba;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mOpenCvCameraView != null)
            mOpenCvCameraView.disableView();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mOpenCvCameraView != null)
            mOpenCvCameraView.disableView();
    }
}

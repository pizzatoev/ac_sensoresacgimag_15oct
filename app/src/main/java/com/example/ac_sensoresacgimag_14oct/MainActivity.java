package com.example.ac_sensoresacgimag_14oct;

import androidx.appcompat.app.AppCompatActivity;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    SensorManager gestorSensores;
    TextView xCoor, yCoor, zCoor, estado, precision;
    Sensor acelerometro;

    TextView xGyro, yGyro, zGyro, estadoGyro, precisionGyro;
    Sensor giroscopio;

    TextView xMag, yMag, zMag, estadoMag, precisionMag;
    Sensor magnetometro;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gestorSensores = (SensorManager) getSystemService(SENSOR_SERVICE);

        xCoor = findViewById(R.id.xcoor);
        yCoor = findViewById(R.id.ycoor);
        zCoor = findViewById(R.id.zcoor);
        estado = findViewById(R.id.estado);
        precision = findViewById(R.id.precision);

        xGyro = findViewById(R.id.xgyro);
        yGyro = findViewById(R.id.ygyro);
        zGyro = findViewById(R.id.zgyro);
        estadoGyro = findViewById(R.id.estadoGyro);
        precisionGyro = findViewById(R.id.precisionGyro);

        xMag = findViewById(R.id.xmag);
        yMag = findViewById(R.id.ymag);
        zMag = findViewById(R.id.zmag);
        estadoMag = findViewById(R.id.estadoMag);
        precisionMag = findViewById(R.id.precisionMag);

        magnetometro = gestorSensores.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        acelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show();
        }



        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene Giroscopio", Toast.LENGTH_LONG).show();
        }

        if (magnetometro != null) {
            gestorSensores.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene Magnetómetro", Toast.LENGTH_LONG).show();
        }

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            xCoor.setText(String.format("X: %.2f", x));
            yCoor.setText(String.format("Y: %.2f", y));
            zCoor.setText(String.format("Z: %.2f", z));

            // Detectar movimiento
            double magnitud = Math.sqrt(x * x + y * y + z * z);
            if (magnitud > 11) {
                estado.setText("¡Demasiado movimiento! Cuidado con el terremoto");
            } else if (magnitud < 9) {
                estado.setText("¡Estás inclinando mucho el teléfono!");
            } else {
                estado.setText("Todo estable. ¡Buen control de gravedad!");
            }
        }

        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float gx = event.values[0];
            float gy = event.values[1];
            float gz = event.values[2];

            xGyro.setText(String.format("X: %.2f", gx));
            yGyro.setText(String.format("Y: %.2f", gy));
            zGyro.setText(String.format("Z: %.2f", gz));

            // Detectar rotación fuerte como en acelerómetro (interpretación tipo estudiante)
            double rotacion = Math.sqrt(gx * gx + gy * gy + gz * gz);
            if (rotacion > 3) {
                estadoGyro.setText("¡Rotación fuerte detectada! ¡Estás girando el dispositivo!");
            } else if (rotacion > 1) {
                estadoGyro.setText("Movimiento moderado, sigue girando...");
            } else {
                estadoGyro.setText("Sin rotación notable. Todo tranquilo");
            }
        }


        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            float mx = event.values[0];
            float my = event.values[1];
            float mz = event.values[2];

            xMag.setText(String.format("X: %.2f µT", mx));
            yMag.setText(String.format("Y: %.2f µT", my));
            zMag.setText(String.format("Z: %.2f µT", mz));

            // Detectar interferencia magnética tipo estudiante con humor
            double campo = Math.sqrt(mx * mx + my * my + mz * mz);
            if (campo > 70) {
                estadoMag.setText("¡Interferencia fuerte! Aleja imanes o metales.");
            } else if (campo > 40) {
                estadoMag.setText("Campo magnético moderado detectado.");
            } else {
                estadoMag.setText("Campo estable. Todo normal 🧭");
            }
        }




    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String mensaje;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                mensaje = "Precisión baja: el sensor está confundido.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                mensaje = "Precisión baja: intenta no moverlo tanto.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                mensaje = "Precisión media: ¡va mejorando!";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                mensaje = "Precisión alta: ¡perfecto!";
                break;
            default:
                mensaje = "Estado desconocido.";
        }
        precision.setText(mensaje);

        if (sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            switch (accuracy) {
                case SensorManager.SENSOR_STATUS_UNRELIABLE:
                    precisionGyro.setText("Precisión baja del giroscopio.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                    precisionGyro.setText("Precisión baja: intenta no mover tan brusco.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                    precisionGyro.setText("Precisión media: datos aceptables.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                    precisionGyro.setText("Precisión alta: rotación detectada con precisión.");
                    break;
                default:
                    precisionGyro.setText("Estado de precisión desconocido.");
            }
        }

        if (sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            switch (accuracy) {
                case SensorManager.SENSOR_STATUS_UNRELIABLE:
                    precisionMag.setText("Precisión baja del magnetómetro.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                    precisionMag.setText("Precisión baja: posible interferencia.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                    precisionMag.setText("Precisión media: lectura aceptable.");
                    break;
                case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                    precisionMag.setText("Precisión alta: medición precisa.");
                    break;
                default:
                    precisionMag.setText("Estado de precisión desconocido.");
            }
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        gestorSensores.unregisterListener(this);
    }
}
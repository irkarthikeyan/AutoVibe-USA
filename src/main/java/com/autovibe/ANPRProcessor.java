package com.autovibe;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.dnn.Dnn;
import org.opencv.dnn.Net;
import net.sourceforge.tess4j.Tesseract;
import java.awt.image.BufferedImage;

public class ANPRProcessor {
    static { System.loadLibrary(Core.NATIVE_LIBRARY_NAME); }

    private VideoCapture camera;
    private Net yolo;
    private Tesseract tesseract;

    public ANPRProcessor() {
        camera = new VideoCapture(0);
        yolo = Dnn.readNetFromONNX("src/main/resources/data/us-plates-yolov8.onnx");
        tesseract = new Tesseract();
        tesseract.setDatapath("src/main/resources/data");
        tesseract.setLanguage("eng+plate_us");
        tesseract.setPageSegMode(7); // Treat as single text line
        tesseract.setTessVariable("tessedit_char_whitelist", "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789");
    }

    public void start() {
        Mat frame = new Mat();
        while (camera.read(frame)) {
            String plate = detectAndReadUSPlate(frame);
            if (plate != null && plate.length() >= 6) {
                System.out.println("DETECTED US PLATE: " + plate);
                Imgproc.putText(frame, "CHARGED: " + plate, new Point(50, 50),
                    Imgproc.FONT_HERSHEY_DUPLEX, 1.5, new Scalar(0, 255, 0), 3);
                StripeCharger.charge(plate);
            }
            HighGui.imshow("PlateSnap USA - Live ANPR", frame);
            if (HighGui.waitKey(1) == 27) break; // ESC
        }
        camera.release();
        HighGui.destroyAllWindows();
    }

    private String detectAndReadUSPlate(Mat frame) {
        Mat blob = Dnn.blobFromImage(frame, 1/255.0, new Size(640, 640), new Scalar(0), true, false);
        yolo.setInput(blob);
        Mat outputs = yolo.forward();

        // Parse YOLO output (simplified for demo)
        for (int i = 0; i < outputs.rows(); i++) {
            float confidence = outputs.get(i, 4)[0];
            if (confidence > 0.6) {
                float x = outputs.get(i, 0)[0];
                float y = outputs.get(i, 1)[0];
                float w = outputs.get(i, 2)[0];
                float h = outputs.get(i, 3)[0];

                int left = (int)((x - w/2) * frame.cols());
                int top = (int)((y - h/2) * frame.rows());
                int right = (int)((x + w/2) * frame.cols());
                int bottom = (int)((y + h/2) * frame.rows());

                Rect rect = new Rect(left, top, right-left, bottom-top);
                Imgproc.rectangle(frame, rect, new Scalar(0, 255, 0), 3);

                Mat plateImg = new Mat(frame, rect);
                BufferedImage buffered = Mat2BufferedImage.convert(plateImg);
                String text = tesseract.doOCR(buffered).trim().replaceAll("[^A-Z0-9]", "");
                if (text.length() >= 6 && text.length() <= 8) {
                    return text;
                }
            }
        }
        return null;
    }
}

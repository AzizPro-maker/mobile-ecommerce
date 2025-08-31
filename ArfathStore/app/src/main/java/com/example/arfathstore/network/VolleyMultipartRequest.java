package com.example.arfathstore.network;

import android.util.Log;
import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyLog;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

public class VolleyMultipartRequest extends Request<NetworkResponse> {
    private final Response.Listener<NetworkResponse> mListener;
    private final Map<String, String> mParams;
    private final Map<String, DataPart> mByteData;
    private final String BOUNDARY = "Boundary-" + System.currentTimeMillis();
    private final String LINE_FEED = "\r\n";

    public VolleyMultipartRequest(String url,
                                  Map<String, String> params,
                                  Map<String, DataPart> byteData,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(Method.POST, url, errorListener);
        this.mListener = listener;
        this.mParams = params;
        this.mByteData = byteData;
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + BOUNDARY;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            // Add text params
            Map<String, String> params = getParams();
            if (params != null && params.size() > 0) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    buildTextPart(bos, entry.getKey(), entry.getValue());
                }
            }

            // Add binary data
            if (mByteData != null && mByteData.size() > 0) {
                for (Map.Entry<String, DataPart> entry : mByteData.entrySet()) {
                    buildDataPart(bos, entry.getValue(), entry.getKey());
                }
            }

            // End of body
            bos.write(("--" + BOUNDARY + "--" + LINE_FEED).getBytes());
            return bos.toByteArray();
        } catch (IOException e) {
            VolleyLog.e("IOException writing to ByteArrayOutputStream");
        }
        return null;
    }

    private void buildTextPart(ByteArrayOutputStream bos, String parameterName, String parameterValue) throws IOException {
        bos.write(("--" + BOUNDARY + LINE_FEED).getBytes());
        bos.write(("Content-Disposition: form-data; name=\"" + parameterName + "\"" + LINE_FEED).getBytes());
        bos.write(("Content-Type: text/plain; charset=UTF-8" + LINE_FEED).getBytes());
        bos.write(LINE_FEED.getBytes());
        bos.write((parameterValue + LINE_FEED).getBytes());
    }

    private void buildDataPart(ByteArrayOutputStream bos, DataPart dataFile, String inputName) throws IOException {
        bos.write(("--" + BOUNDARY + LINE_FEED).getBytes());
        bos.write(("Content-Disposition: form-data; name=\"" + inputName + "\"; filename=\"" + dataFile.getFileName() + "\"" + LINE_FEED).getBytes());
        bos.write(("Content-Type: " + dataFile.getType() + LINE_FEED).getBytes());
        bos.write(LINE_FEED.getBytes());
        bos.write(dataFile.getContent());
        bos.write(LINE_FEED.getBytes());
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, getCacheEntry());
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }

    public static class DataPart {
        private String fileName;
        private byte[] content;
        private String type;

        public DataPart(String name, byte[] data, String mimeType) {
            fileName = name;
            content = data;
            type = mimeType;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getContent() {
            return content;
        }

        public String getType() {
            return type;
        }
    }
}
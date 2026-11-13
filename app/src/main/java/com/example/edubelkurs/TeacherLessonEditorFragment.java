package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.edubelkurs.models.CourseHierarchyResponse;
import com.example.edubelkurs.models.CreateSectionMaterialRequest;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class TeacherLessonEditorFragment extends Fragment {

    // === ПРАВИЛЬНЫЙ НАБОР ПЕРЕМЕННЫХ ===
    private String orgId, courseId, moduleId, sectionId;
    private boolean isEditMode = false;
    private int nextOrderIndex = 0;

    private Spinner spinnerModules;
    private List<com.example.edubelkurs.models.ModuleResponse> courseModules = new ArrayList<>();
    private String selectedModuleId = null;

    // === ПРАВИЛЬНЫЙ newInstance НА 7 ПАРАМЕТРОВ ===
    public static TeacherLessonEditorFragment newInstance(String courseId, String moduleId, String sectionId, String title, String videoUrl, String contentText, boolean isEdit) {
        TeacherLessonEditorFragment fragment = new TeacherLessonEditorFragment();
        Bundle args = new Bundle();
        args.putString("courseId", courseId);
        args.putString("moduleId", moduleId);
        args.putString("sectionId", sectionId);
        args.putString("title", title);
        args.putString("videoUrl", videoUrl);
        args.putString("contentText", contentText);
        args.putBoolean("isEdit", isEdit);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_lesson_editor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);

        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
            moduleId = getArguments().getString("moduleId");
            sectionId = getArguments().getString("sectionId");
            isEditMode = getArguments().getBoolean("isEdit", false);
        }

        spinnerModules = view.findViewById(R.id.spinnerModules);

        ViewGroup header = view.findViewById(R.id.header);
        TextView titleView = (TextView) header.getChildAt(1);

        if (isEditMode) {
            titleView.setText("Редактор раздела");
            ((EditText) view.findViewById(R.id.etSectionTitle)).setText(getArguments().getString("title", ""));
            ((EditText) view.findViewById(R.id.etVideoLink)).setText(getArguments().getString("videoUrl", ""));
            ((EditText) view.findViewById(R.id.etRichText)).setText(getArguments().getString("contentText", ""));
        } else {
            titleView.setText("Новый раздел");
            ((EditText) view.findViewById(R.id.etSectionTitle)).setText("");
            ((EditText) view.findViewById(R.id.etRichText)).setText("");
        }

        view.findViewById(R.id.btnBack).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        loadModulesForSpinner();

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            EditText etTitle = view.findViewById(R.id.etSectionTitle);
            EditText etVideo = view.findViewById(R.id.etVideoLink);
            EditText etContent = view.findViewById(R.id.etRichText);

            String title = etTitle.getText().toString().trim();
            String videoUrl = etVideo.getText().toString().trim();
            String contentText = etContent.getText().toString().trim();

            int selectedPosition = spinnerModules.getSelectedItemPosition();
            if (selectedPosition != android.widget.AdapterView.INVALID_POSITION && !courseModules.isEmpty()) {
                selectedModuleId = courseModules.get(selectedPosition).getId();
            }

            if (selectedModuleId == null) {
                Toast.makeText(getContext(), "Выберите модуль", Toast.LENGTH_SHORT).show();
                return;
            }

            if (title.isEmpty()) {
                Toast.makeText(getContext(), "Введите название раздела", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = videoUrl.isEmpty() ? "text" : "video";

            if (!isEditMode) {
                createNewSection(title, type, videoUrl, contentText, selectedModuleId);
            } else {
                updateExistingSection(title, type, videoUrl, contentText, selectedModuleId);
            }
        });
    }

    private void loadModulesForSpinner() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getCourseHierarchy(orgId, courseId).enqueue(new Callback<CourseHierarchyResponse>() {
            @Override
            public void onResponse(Call<CourseHierarchyResponse> call, Response<CourseHierarchyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    courseModules = response.body().getModules();

                    if (courseModules == null || courseModules.isEmpty()) {
                        Toast.makeText(getContext(), "Сначала создайте хотя бы один модуль", Toast.LENGTH_LONG).show();
                        requireActivity().getSupportFragmentManager().popBackStack();
                        return;
                    }

                    List<String> moduleTitles = new ArrayList<>();
                    int selectionIndex = 0;
                    for (int i = 0; i < courseModules.size(); i++) {
                        com.example.edubelkurs.models.ModuleResponse module = courseModules.get(i);
                        moduleTitles.add(module.getTitle());

                        if (moduleId != null && moduleId.equals(module.getId())) {
                            selectionIndex = i;
                        }
                    }

                    ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, moduleTitles);
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerModules.setAdapter(spinnerAdapter);
                    spinnerModules.setSelection(selectionIndex);
                }
            }
            @Override
            public void onFailure(Call<CourseHierarchyResponse> call, Throwable t) {}
        });
    }

    private void createNewSection(String title, String type, String videoUrl, String contentText, String targetModuleId) {
        CreateSectionMaterialRequest request = new CreateSectionMaterialRequest(
                targetModuleId, title, type, nextOrderIndex,
                videoUrl.isEmpty() ? null : videoUrl,
                contentText.isEmpty() ? null : contentText, null
        );

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.createSection(orgId, courseId, targetModuleId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Раздел успешно сохранен!", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                } else {
                    Toast.makeText(getContext(), "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }

    private void updateExistingSection(String title, String type, String videoUrl, String contentText, String targetModuleId) {
        CreateSectionMaterialRequest request = new CreateSectionMaterialRequest(
                targetModuleId, title, type, nextOrderIndex,
                videoUrl.isEmpty() ? null : videoUrl,
                contentText.isEmpty() ? null : contentText, null
        );

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.updateSection(orgId, courseId, targetModuleId, sectionId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Раздел обновлен!", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                } else {
                    Toast.makeText(getContext(), "Ошибка обновления", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }
}
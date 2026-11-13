package com.example.edubelkurs;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.adapters.ModuleEditAdapter;
import com.example.edubelkurs.models.CourseHierarchyResponse;
import com.example.edubelkurs.models.ModuleResponse;
import com.example.edubelkurs.models.SectionResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherCourseContentFragment extends Fragment {

    private String orgId;
    private String courseId;
    private View layoutContent, layoutParticipants, cardEditMode, cardDescription, fabAddContent;
    private TextView tabContentText, tabParticipantsText, tvParticipantsCount;
    private View tabContentLine;
    private RecyclerView rvParticipants;
    private String currentCourseTitle = "";
    private String currentCourseDescription = "";

    private RecyclerView rvModules;
    private ModuleEditAdapter adapter;
    private ItemTouchHelper itemTouchHelper;
    private boolean isEditMode = false;

    // Метод для создания фрагмента с передачей courseId
    public static TeacherCourseContentFragment newInstance(String courseId) {
        TeacherCourseContentFragment fragment = new TeacherCourseContentFragment();
        Bundle args = new Bundle();
        args.putString("courseId", courseId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_cours_content_teacher, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- ДОБАВЛЕННЫЙ КОД ---
        // Скрываем нижнее меню при открытии
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottomNavCard);
            if (bottomNav != null) bottomNav.setVisibility(View.GONE);
        }

        // Обработка кнопки "Назад" (убедись, что ID в fragment_edit_cours_content_teacher.xml = btnBack)
        View btnBack = view.findViewById(R.id.btnTopAction);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }

        // Находим элементы для переключения вкладок
        layoutParticipants = view.findViewById(R.id.layoutParticipantsContent);
        cardEditMode = view.findViewById(R.id.cardEditMode);
        cardDescription = view.findViewById(R.id.cardDescription);
        fabAddContent = view.findViewById(R.id.fabAddContent);

        tabContentText = view.findViewById(R.id.tabContentText);
        tabParticipantsText = view.findViewById(R.id.tabParticipants);
        tabContentLine = view.findViewById(R.id.tabContentLine);

        tvParticipantsCount = view.findViewById(R.id.tvParticipantsCount);
        rvParticipants = view.findViewById(R.id.rvParticipants);

        // Обработка клика по вкладке "Контент"
        view.findViewById(R.id.layoutTabs).findViewById(R.id.tabContentText).setOnClickListener(v -> {
            switchToContentTab();
        });

        // Обработка клика по вкладке "Участники"
        tabParticipantsText.setOnClickListener(v -> {
            switchToParticipantsTab();
        });

        cardDescription.setOnClickListener(v -> {
            if (isEditMode) {
                showEditDescriptionDialog();
            }
        });

        orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);
        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
        }

        View fabAddContent = view.findViewById(R.id.fabAddContent);
        if (fabAddContent != null) {
            fabAddContent.setOnClickListener(v -> {
                AddTestMaterialsFragment bottomSheet = new AddTestMaterialsFragment();
                bottomSheet.setOnContentSelectListener(new AddTestMaterialsFragment.OnContentSelectListener() {
                    @Override
                    public void onAddModule() {
                        showCreateModuleDialog(null);
                    }

                    @Override
                    public void onAddSection() {
                        boolean hasModules = false;
                        if (adapter != null && adapter.getItemCount() > 0) {
                            for (int i = 0; i < adapter.getItemCount(); i++) {
                                if (adapter.getItems().get(i) instanceof ModuleResponse) {
                                    hasModules = true;
                                    break;
                                }
                            }
                        }

                        if (!hasModules) {
                            Toast.makeText(getContext(), "Сначала создайте хотя бы один модуль!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        TeacherLessonEditorFragment fragment = TeacherLessonEditorFragment.newInstance(
                                courseId, null, null, "", "", "", false
                        );
                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainer, fragment)
                                .addToBackStack(null)
                                .commit();
                    }

                    @Override
                    public void onAddTest() {
                        // Переход на экран создания теста с добавлением тега в BackStack
                        TeacherNewTestFragment fragment = TeacherNewTestFragment.newInstance(courseId, null);
                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainer, fragment)
                                .addToBackStack("TeacherCourseContentFragment") // <-- ВАЖНО: Добавили этот тег!
                                .commit();
                    }
                });
                bottomSheet.show(getChildFragmentManager(), "AddContentBottomSheet");
            });
        }

        rvModules = view.findViewById(R.id.rvModules);
        rvModules.setLayoutManager(new LinearLayoutManager(getContext()));

        setupEditModeSwitch(view);
        setupDragAndDrop();

        if (orgId != null && courseId != null) {
            loadCourseHierarchy();
        } else {
            Toast.makeText(getContext(), "Ошибка: ID курса не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupEditModeSwitch(View view) {
        com.google.android.material.card.MaterialCardView switchEditMode = view.findViewById(R.id.switchEditMode);
        com.google.android.material.card.MaterialCardView switchThumbMode = view.findViewById(R.id.switchThumbMode);

        setSwitchState(switchEditMode, switchThumbMode, isEditMode);

        switchEditMode.setOnClickListener(v -> {
            isEditMode = !isEditMode;
            setSwitchState(switchEditMode, switchThumbMode, isEditMode);

            if (adapter != null) {
                adapter.setEditMode(isEditMode);
            }
        });
    }

    private void setSwitchState(com.google.android.material.card.MaterialCardView track, com.google.android.material.card.MaterialCardView thumb, boolean isOn) {
        android.widget.FrameLayout.LayoutParams params = (android.widget.FrameLayout.LayoutParams) thumb.getLayoutParams();
        if (isOn) {
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#2563EB"));
            params.gravity = android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.END;
            params.setMarginStart(0);
            params.setMarginEnd(dipToPixels(3));
        } else {
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"));
            params.gravity = android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START;
            params.setMarginStart(dipToPixels(3));
            params.setMarginEnd(0);
        }
        thumb.setLayoutParams(params);
        thumb.requestLayout();
    }
    private int dipToPixels(float dipValue) {
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dipValue, metrics);
    }

    private void setupDragAndDrop() {
        ItemTouchHelper.Callback callback = new ItemTouchHelper.Callback() {
            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                return makeMovementFlags(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                int fromPosition = viewHolder.getAdapterPosition();
                int toPosition = target.getAdapterPosition();

                if (adapter != null) {
                    Object fromItem = adapter.getItems().get(fromPosition);
                    if (fromItem instanceof SectionResponse && toPosition == 0) return false;
                    if (fromItem instanceof ModuleResponse && target.getAdapterPosition() == 0) return true;
                    adapter.onItemMove(fromPosition, toPosition);
                }
                return true;
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                saveAllSectionsOrderToServer();
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) { }

            @Override
            public boolean isLongPressDragEnabled() {
                return false;
            }
        };

        itemTouchHelper = new ItemTouchHelper(callback);
        itemTouchHelper.attachToRecyclerView(rvModules);
    }

    private void loadCourseHierarchy() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getCourseHierarchy(orgId, courseId).enqueue(new Callback<CourseHierarchyResponse>() {
            @Override
            public void onResponse(Call<CourseHierarchyResponse> call, Response<CourseHierarchyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CourseHierarchyResponse course = response.body();

                    // Сохраняем для редактирования
                    currentCourseTitle = course.getTitle();
                    currentCourseDescription = course.getDescription() != null ? course.getDescription() : "";

                    TextView tvCourseTitle = getView().findViewById(R.id.tvCourseTitle);
                    TextView tvDescription = getView().findViewById(R.id.tvDescription);

                    if (tvCourseTitle != null) tvCourseTitle.setText(currentCourseTitle);

                    // Защита от пустого описания: если его нет, пишем подсказку
                    if (tvDescription != null) {
                        if (currentCourseDescription.trim().isEmpty()) {
                            tvDescription.setText("Нажмите, чтобы добавить описание курса...");
                            tvDescription.setTextColor(android.graphics.Color.parseColor("#94A3B8")); // Серый цвет
                        } else {
                            tvDescription.setText(currentCourseDescription);
                            tvDescription.setTextColor(android.graphics.Color.parseColor("#64748B")); // Обычный цвет
                        }
                    }

                    java.util.List<Object> flattenedContent = new java.util.ArrayList<>();

                    if (course.getModules() != null) {
                        for (ModuleResponse module : course.getModules()) {
                            flattenedContent.add(module);
                            if (module.getSections() != null && !module.getSections().isEmpty()) {
                                flattenedContent.addAll(module.getSections());
                            }
                        }
                    }

                    // ВОТ ЭТОТ БЛОК БЫЛ ПОТЕРЯН: Создаем адаптер заново
                    adapter = new ModuleEditAdapter(flattenedContent, new ModuleEditAdapter.OnItemActionListener() {
                        @Override
                        public void onStartDrag(RecyclerView.ViewHolder viewHolder) {
                            if (isEditMode) itemTouchHelper.startDrag(viewHolder);
                        }

                        @Override
                        public void onEditModule(ModuleResponse module) {
                            showCreateModuleDialog(module);
                        }

                        @Override
                        public void onDeleteModule(ModuleResponse module) {
                            deleteModuleOnServer(module);
                        }

                        @Override
                        public void onEditSection(SectionResponse section, String parentModuleId) {
                            String video = section.getMaterial() != null && section.getMaterial().getVideoUrl() != null ? section.getMaterial().getVideoUrl() : "";
                            String text = section.getMaterial() != null && section.getMaterial().getContentText() != null ? section.getMaterial().getContentText() : "";

                            TeacherLessonEditorFragment fragment = TeacherLessonEditorFragment.newInstance(
                                    courseId, parentModuleId, section.getId(), section.getTitle(), video, text, true
                            );
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, fragment)
                                    .addToBackStack(null)
                                    .commit();
                        }

                        @Override
                        public void onEditTest(SectionResponse section, String parentModuleId) {
                            if (section.getTestId() == null) {
                                Toast.makeText(getContext(), "Ошибка: ID теста отсутствует", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            TeacherNewTestFragment fragment = TeacherNewTestFragment.newInstance(courseId, section.getTestId());
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, fragment)
                                    .addToBackStack("TeacherCourseContentFragment")
                                    .commit();
                        }

                        @Override
                        public void onDeleteSection(SectionResponse section, String parentModuleId) {
                            deleteSectionOnServer(section, parentModuleId);
                        }
                    });

                    adapter.setEditMode(isEditMode);
                    if (rvModules != null) {
                        rvModules.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onFailure(Call<CourseHierarchyResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCreateModuleDialog(ModuleResponse moduleToEdit) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle(moduleToEdit == null ? "Новый модуль" : "Изменить модуль");

        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setHint("Введите название (напр. 'Введение в HTML')");
        if (moduleToEdit != null) input.setText(moduleToEdit.getTitle());
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String title = input.getText().toString().trim();
            if (!title.isEmpty()) {
                if (moduleToEdit == null) {
                    createNewModuleOnServer(title);
                } else {
                    updateModuleOnServer(moduleToEdit.getId(), title);
                }
            } else {
                Toast.makeText(getContext(), "Название не может быть пустым", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void createNewModuleOnServer(String title) {
        int nextOrderIndex = adapter != null ? adapter.getItemCount() : 0;
        com.example.edubelkurs.models.CreateModuleRequest request = new com.example.edubelkurs.models.CreateModuleRequest(courseId, title, nextOrderIndex);
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.createModule(orgId, courseId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) loadCourseHierarchy();
                else Toast.makeText(getContext(), "Ошибка создания модуля", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }

    private void updateModuleOnServer(String moduleId, String newTitle) {
        com.example.edubelkurs.models.CreateModuleRequest request = new com.example.edubelkurs.models.CreateModuleRequest(courseId, newTitle, 0);
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.updateModule(orgId, courseId, moduleId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) loadCourseHierarchy();
            }
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }

    private void deleteModuleOnServer(ModuleResponse module) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Удаление")
                .setMessage("Точно удалить модуль '" + module.getTitle() + "' и все его разделы?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.deleteModule(orgId, courseId, module.getId()).enqueue(new Callback<java.util.Map<String, String>>() {
                        @Override
                        public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                            if (response.isSuccessful()) loadCourseHierarchy();
                        }
                        @Override
                        public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteSectionOnServer(SectionResponse section, String moduleId) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Удаление")
                .setMessage("Точно удалить раздел '" + section.getTitle() + "'?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.deleteSection(orgId, courseId, moduleId, section.getId()).enqueue(new Callback<java.util.Map<String, String>>() {
                        @Override
                        public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                            if (response.isSuccessful()) loadCourseHierarchy();
                        }
                        @Override
                        public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void saveAllSectionsOrderToServer() {
        if (adapter == null) return;
        java.util.List<java.util.Map<String, Object>> reorderList = new java.util.ArrayList<>();
        String currentModuleId = null;
        int currentSectionIndex = 0;

        for (int i = 0; i < adapter.getItemCount(); i++) {
            Object item = adapter.getItems().get(i);
            if (item instanceof ModuleResponse) {
                currentModuleId = ((ModuleResponse) item).getId();
                currentSectionIndex = 0;
            } else if (item instanceof SectionResponse) {
                if (currentModuleId != null) {
                    SectionResponse section = (SectionResponse) item;
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", section.getId());
                    map.put("orderIndex", currentSectionIndex);
                    map.put("moduleId", currentModuleId);
                    reorderList.add(map);
                    currentSectionIndex++;
                }
            }
        }
        if (reorderList.isEmpty()) return;

        java.util.Map<String, java.util.List<java.util.Map<String, Object>>> requestBody = new java.util.HashMap<>();
        requestBody.put("items", reorderList);

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.reorderSections(orgId, courseId, requestBody).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {}
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }

    private void switchToContentTab() {
        // Визуально делаем "Контент" активным
        tabContentText.setTextColor(android.graphics.Color.parseColor("#2563EB"));
        tabContentLine.setVisibility(View.VISIBLE);
        tabParticipantsText.setTextColor(android.graphics.Color.parseColor("#64748B"));

        // Показываем контент
        cardEditMode.setVisibility(View.VISIBLE);
        cardDescription.setVisibility(View.VISIBLE);
        rvModules.setVisibility(View.VISIBLE);
        if (fabAddContent != null) fabAddContent.setVisibility(View.VISIBLE);

        // Скрываем участников
        layoutParticipants.setVisibility(View.GONE);
    }

    private void switchToParticipantsTab() {
        // Визуально делаем "Участники" активным
        tabParticipantsText.setTextColor(android.graphics.Color.parseColor("#2563EB"));
        tabContentLine.setVisibility(View.GONE);
        tabContentText.setTextColor(android.graphics.Color.parseColor("#64748B"));

        // Скрываем контент
        cardEditMode.setVisibility(View.GONE);
        cardDescription.setVisibility(View.GONE);
        rvModules.setVisibility(View.GONE);
        if (fabAddContent != null) fabAddContent.setVisibility(View.GONE);

        // Показываем участников и загружаем их
        layoutParticipants.setVisibility(View.VISIBLE);
        loadParticipants();
    }

    private void loadParticipants() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getCourseParticipants(orgId, courseId).enqueue(new Callback<java.util.List<com.example.edubelkurs.models.CourseParticipantResponse>>() {
            @Override
            public void onResponse(Call<java.util.List<com.example.edubelkurs.models.CourseParticipantResponse>> call, Response<java.util.List<com.example.edubelkurs.models.CourseParticipantResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<com.example.edubelkurs.models.CourseParticipantResponse> list = response.body();
                    tvParticipantsCount.setText("Записано: " + list.size() + " студентов");

                    // Подключаем адаптер со слушателем удаления
                    rvParticipants.setAdapter(new com.example.edubelkurs.adapters.CourseParticipantsAdapter(list, participant -> {
                        removeParticipantFromServer(participant);
                    }));
                }
            }
            @Override
            public void onFailure(Call<java.util.List<com.example.edubelkurs.models.CourseParticipantResponse>> call, Throwable t) {}
        });
    }

    private void removeParticipantFromServer(com.example.edubelkurs.models.CourseParticipantResponse participant) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Исключение студента")
                .setMessage("Точно исключить " + participant.getFirstName() + " " + participant.getLastName() + " из курса?")
                .setPositiveButton("Исключить", (dialog, which) -> {
                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.removeParticipant(orgId, courseId, participant.getUserId()).enqueue(new Callback<java.util.Map<String, String>>() {
                        @Override
                        public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                            if (response.isSuccessful()) loadParticipants(); // Обновляем список
                        }
                        @Override
                        public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showEditDescriptionDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Описание курса");

        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setText(currentCourseDescription);
        input.setSingleLine(false);
        input.setLines(4);
        input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newDesc = input.getText().toString().trim();
            updateCourseDescriptionOnServer(newDesc);
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void updateCourseDescriptionOnServer(String newDescription) {
        com.example.edubelkurs.models.CreateCourseRequest request = new com.example.edubelkurs.models.CreateCourseRequest(
                currentCourseTitle, newDescription, null, null, null, null
        );
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.updateCourse(orgId, courseId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    loadCourseHierarchy(); // Обновит текст на экране
                    Toast.makeText(getContext(), "Описание обновлено", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Возвращаем нижнее меню при любом варианте закрытия фрагмента
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottomNavCard);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.VISIBLE);
            }
        }
    }

}
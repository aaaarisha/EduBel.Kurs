package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.yuyakaido.android.cardstackview.CardStackLayoutManager;
import com.yuyakaido.android.cardstackview.CardStackListener;
import com.yuyakaido.android.cardstackview.CardStackView;
import com.yuyakaido.android.cardstackview.Direction;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LocalAdminDashboardFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LocalAdminDashboardFragment extends Fragment {

    private CardStackLayoutManager layoutManager;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public LocalAdminDashboardFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment LocalAdminDashboardFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static LocalAdminDashboardFragment newInstance(String param1, String param2) {
        LocalAdminDashboardFragment fragment = new LocalAdminDashboardFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_local_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvOrgNameHeader = view.findViewById(R.id.tvOrgNameHeader);

        // Читаем данные из хранилища (сохраненные при логине)
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String savedOrgId = prefs.getString("orgId", null);
        String savedOrgName = prefs.getString("orgName", null);

        // Находим TextView для имени и устанавливаем текст
        String userName = prefs.getString("userName", "Администратор");
        TextView tvUserName = view.findViewById(R.id.tvUserName); // УБЕДИСЬ ЧТО ДОБАВИЛ ID В XML
        if (tvUserName != null) {
            tvUserName.setText(userName);
        }

        if (savedOrgId != null && savedOrgName != null) {
            // Админ уже привязан к организации
            tvOrgNameHeader.setText("ОРГАНИЗАЦИЯ \"" + savedOrgName.toUpperCase() + "\"");

            // Запрещаем открывать диалог, выводим сообщение
            tvOrgNameHeader.setOnClickListener(v -> {
                android.widget.Toast.makeText(getContext(), "Вы уже состоите в организации", android.widget.Toast.LENGTH_SHORT).show();
            });
        } else {
            // Админ еще без организации
            tvOrgNameHeader.setText("ВЫБРАТЬ ОРГАНИЗАЦИЮ");

            // Показываем диалог автоматически при входе
            new OrgSelectionDialog().show(getChildFragmentManager(), "OrgDialog");

            // Позволяем открывать диалог вручную по клику на шапку
            tvOrgNameHeader.setOnClickListener(v -> {
                new OrgSelectionDialog().show(getChildFragmentManager(), "OrgDialog");
            });
        }

        android.widget.LinearLayout layoutRequestsHeader = view.findViewById(R.id.layoutRequestsHeader);
        if (layoutRequestsHeader != null) {
            layoutRequestsHeader.setOnClickListener(v -> {
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new LocalAdminRequestsFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // Обработка клика "Все" для перехода к списку курсов
        TextView tvViewAllCourses = view.findViewById(R.id.tvViewAllCourses);
        if (tvViewAllCourses != null) {
            tvViewAllCourses.setOnClickListener(v -> {
                if (getActivity() instanceof LocalAdminActivity) {
                    LocalAdminActivity activity = (LocalAdminActivity) getActivity();

                    // 1. Меняем сам фрагмент на экране
                    activity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragmentContainer, new LocalOrganisationCoursesFragment())
                            .commit();

                    // 2. Перекрашиваем кнопку в нижней панели на "Организация"
                    activity.selectNavItem(R.id.navOrganizations);
                }
            });
        }

        // Находим элемент на экране
        CardStackView csvRequestsFeed = view.findViewById(R.id.csvRequestsFeed);

        // Инициализируем классовую переменную и передаем слушатель в конструктор
        layoutManager = new CardStackLayoutManager(getContext(), new CardStackListener() {
            @Override
            public void onCardDragging(Direction direction, float ratio) {}

            @Override
            public void onCardSwiped(Direction direction) {
                com.example.edubelkurs.adapters.LocalRequestAdapter currentAdapter =
                        (com.example.edubelkurs.adapters.LocalRequestAdapter) csvRequestsFeed.getAdapter();

                // Теперь layoutManager доступен внутри слушателя
                if (currentAdapter != null && savedOrgId != null && layoutManager != null) {
                    // Берем заявку, которую только что смахнули
                    Map<String, String> request = currentAdapter.getRequests().get(layoutManager.getTopPosition() - 1);
                    String reqId = request.get("id");

                    com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

                    retrofit2.Callback<Map<String, String>> callback = new retrofit2.Callback<Map<String, String>>() {
                        @Override
                        public void onResponse(retrofit2.Call<Map<String, String>> call, retrofit2.Response<Map<String, String>> response) {}
                        @Override
                        public void onFailure(retrofit2.Call<Map<String, String>> call, Throwable t) {}
                    };

                    if (direction == Direction.Right) {
                        api.approveTeacherRequest(savedOrgId, reqId).enqueue(callback);
                    } else if (direction == Direction.Left) {
                        api.rejectTeacherRequest(savedOrgId, reqId).enqueue(callback);
                    }
                }
            }

            @Override
            public void onCardRewound() {}
            @Override
            public void onCardCanceled() {}
            @Override
            public void onCardAppeared(View view, int position) {}
            @Override
            public void onCardDisappeared(View view, int position) {}
        });

        csvRequestsFeed.setLayoutManager(layoutManager);

        // Загружаем заявки ТОЛЬКО ПОСЛЕ того, как инициализировали CardStackView
        if (savedOrgId != null) {
            loadRequests(savedOrgId, csvRequestsFeed);
            loadStats(savedOrgId); // <-- Добавляем вызов
            loadLatestCourses(savedOrgId);
        }
    }

    private void loadRequests(String orgId, com.yuyakaido.android.cardstackview.CardStackView csvRequestsFeed) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        api.getOrganizationRequests(orgId).enqueue(new retrofit2.Callback<java.util.List<java.util.Map<String, String>>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<java.util.Map<String, String>>> call, retrofit2.Response<java.util.List<java.util.Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<java.util.Map<String, String>> dataList = response.body();

                    // Устанавливаем адаптер с новым слушателем кликов по кнопкам
                    com.example.edubelkurs.adapters.LocalRequestAdapter adapter = new com.example.edubelkurs.adapters.LocalRequestAdapter(dataList, new com.example.edubelkurs.adapters.LocalRequestAdapter.OnRequestActionListener() {
                        @Override
                        public void onApproveClick(java.util.Map<String, String> req) {
                            com.yuyakaido.android.cardstackview.SwipeAnimationSetting setting = new com.yuyakaido.android.cardstackview.SwipeAnimationSetting.Builder()
                                    .setDirection(com.yuyakaido.android.cardstackview.Direction.Right)
                                    .build();
                            layoutManager.setSwipeAnimationSetting(setting);
                            csvRequestsFeed.swipe();
                        }

                        @Override
                        public void onRejectClick(java.util.Map<String, String> req) {
                            com.yuyakaido.android.cardstackview.SwipeAnimationSetting setting = new com.yuyakaido.android.cardstackview.SwipeAnimationSetting.Builder()
                                    .setDirection(com.yuyakaido.android.cardstackview.Direction.Left)
                                    .build();
                            layoutManager.setSwipeAnimationSetting(setting);
                            csvRequestsFeed.swipe();
                        }
                    });
                    csvRequestsFeed.setAdapter(adapter);

                    // Обновляем цифру на синем бейдже
                    android.widget.TextView tvRequestsBadgeCount = getView().findViewById(R.id.tvRequestsBadgeCount);
                    if (tvRequestsBadgeCount != null) {
                        tvRequestsBadgeCount.setText(String.valueOf(dataList.size()));
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<java.util.Map<String, String>>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка загрузки заявок", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadStats(String orgId) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);
        api.getOrganizationMembers(orgId).enqueue(new retrofit2.Callback<java.util.List<com.example.edubelkurs.models.UserModel>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> call, retrofit2.Response<java.util.List<com.example.edubelkurs.models.UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int studentsCount = 0;
                    int teachersCount = 0;

                    for (com.example.edubelkurs.models.UserModel member : response.body()) {
                        if ("student".equals(member.getUiMode())) {
                            studentsCount++;
                        } else if ("teacher".equals(member.getUiMode())) {
                            teachersCount++;
                        }
                    }

                    // Находим TextView и обновляем счетчики
                    // ВНИМАНИЕ: Нужно добавить эти ID в XML
                    TextView tvStudentsCount = getView().findViewById(R.id.tvStudentsCount);
                    TextView tvTeachersCount = getView().findViewById(R.id.tvTeachersCount);

                    if (tvStudentsCount != null) tvStudentsCount.setText(String.valueOf(studentsCount));
                    if (tvTeachersCount != null) tvTeachersCount.setText(String.valueOf(teachersCount));
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Не удалось загрузить статистику", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadLatestCourses(String orgId) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);
        api.getOrganizationCourses(orgId).enqueue(new retrofit2.Callback<java.util.List<com.example.edubelkurs.models.CourseResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.example.edubelkurs.models.CourseResponse>> call, retrofit2.Response<java.util.List<com.example.edubelkurs.models.CourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<com.example.edubelkurs.models.CourseResponse> allCourses = response.body();

                    int limit = Math.min(allCourses.size(), 5);
                    java.util.List<com.example.edubelkurs.models.CourseResponse> latestCourses = allCourses.subList(0, limit);

                    androidx.recyclerview.widget.RecyclerView rvLatestCourses = getView().findViewById(R.id.rvLatestCourses);
                    if (rvLatestCourses != null) {
                        // Используем наш НОВЫЙ адаптер для дашборда!
                        com.example.edubelkurs.adapters.DashboardCoursesAdapter adapter = new com.example.edubelkurs.adapters.DashboardCoursesAdapter(latestCourses, course -> {
                            // В будущем здесь можно прописать переход на экран курса для админа
                        });
                        rvLatestCourses.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.example.edubelkurs.models.CourseResponse>> call, Throwable t) {
                // Ошибка загрузки
            }
        });
    }

}
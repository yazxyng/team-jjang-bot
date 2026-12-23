package com.teamjjang.plan;

import com.teamjjang.project.ProjectType;
import com.teamjjang.task.TaskPriority;
import java.util.List;
import static com.teamjjang.task.TaskPriority.*;

/** 프로젝트 유형별 기본 작업. 시간은 출발점일 뿐이며 팀이 고쳐 쓰는 것을 전제로 한다. */
final class PlanTemplates {
    /** after는 끝나야 하는 앞 작업의 순번, overlap은 그중 급하면 동시에 진행해도 되는 작업의 순번. */
    record Item(String title, String category, TaskPriority priority, int optimistic, int likely, int pessimistic,
                List<Integer> after, List<Integer> overlap) {}
    private PlanTemplates() {}

    static List<Item> of(ProjectType type) {
        return switch (type) {
            case CONTEST -> List.of(
                    item("아이디어 구체화", "기획", MUST, 2, 4, 8, List.of(), List.of()),
                    item("자료·사례 조사", "조사", SHOULD, 2, 4, 6, List.of(), List.of(0)),
                    item("기능·화면 기획", "기획", MUST, 3, 5, 8, List.of(0), List.of()),
                    item("화면 디자인", "디자인", MUST, 4, 8, 12, List.of(), List.of(2)),
                    item("핵심 기능 제작", "개발", MUST, 10, 16, 28, List.of(2), List.of()),
                    item("추가 기능 제작", "개발", COULD, 3, 6, 10, List.of(4), List.of()),
                    item("테스트·수정", "개발", MUST, 3, 5, 8, List.of(3, 5), List.of()),
                    item("발표자료 제작", "발표", MUST, 3, 5, 8, List.of(1), List.of(4)),
                    item("발표 연습·제출", "발표", MUST, 1, 2, 4, List.of(6, 7), List.of()));
            case ASSESSMENT -> List.of(
                    item("평가 기준·주제 정리", "기획", MUST, 1, 2, 3, List.of(), List.of()),
                    item("자료 조사", "조사", MUST, 2, 4, 7, List.of(0), List.of()),
                    item("내용 정리·초안 작성", "기획", MUST, 3, 5, 8, List.of(), List.of(1)),
                    item("그림·표 자료 제작", "디자인", COULD, 1, 3, 5, List.of(2), List.of()),
                    item("최종본 완성", "기획", MUST, 1, 2, 4, List.of(2, 3), List.of()),
                    item("검토·제출", "발표", MUST, 1, 1, 2, List.of(4), List.of()));
            case PRESENTATION -> List.of(
                    item("주제·발표 흐름 정하기", "기획", MUST, 1, 2, 4, List.of(), List.of()),
                    item("자료 조사", "조사", MUST, 2, 4, 7, List.of(0), List.of()),
                    item("발표 대본 작성", "발표", MUST, 2, 3, 5, List.of(1), List.of()),
                    item("발표자료 제작", "디자인", MUST, 3, 5, 8, List.of(), List.of(1)),
                    item("시각 효과·영상 추가", "디자인", COULD, 1, 3, 6, List.of(3), List.of()),
                    item("발표 연습", "발표", MUST, 1, 2, 4, List.of(2, 4), List.of()));
            case ETC -> List.of(
                    item("목표·할 일 정리", "기획", MUST, 1, 2, 4, List.of(), List.of()),
                    item("자료 조사", "조사", SHOULD, 2, 3, 6, List.of(), List.of(0)),
                    item("결과물 제작", "개발", MUST, 6, 10, 16, List.of(0), List.of()),
                    item("디자인 다듬기", "디자인", COULD, 2, 3, 6, List.of(2), List.of()),
                    item("검토·마무리", "발표", MUST, 1, 2, 4, List.of(1, 3), List.of()));
        };
    }
    private static Item item(String title, String category, TaskPriority priority, int optimistic, int likely, int pessimistic,
                             List<Integer> after, List<Integer> overlap) {
        return new Item(title, category, priority, optimistic, likely, pessimistic, after, overlap);
    }
}

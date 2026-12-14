package shop.domain;

import shop.infra.PgClient;

public record Order(int amount) {
    public void pay(PgClient pg) {
        pg.approve(amount);
    }
}
// 일부러 규칙을 어기는 코드: 도메인이 인프라에 의존한다.

package platform.qa.entities;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DelegationPojoTest {

  @Test
  void statusModel_allArgsAndGetters() {
    StatusModel status = new StatusModel("ACTIVE", "Active");

    assertThat(status.getCode()).isEqualTo("ACTIVE");
    assertThat(status.getTitle()).isEqualTo("Active");
  }

  @Test
  void statusModel_noArgsAndSetters() {
    StatusModel status = new StatusModel();
    assertThat(status.getCode()).isNull();
    assertThat(status.getTitle()).isNull();

    status.setCode("C");
    status.setTitle("T");

    assertThat(status.getCode()).isEqualTo("C");
    assertThat(status.getTitle()).isEqualTo("T");
  }

  @Test
  void statusModel_completedConstant() {
    assertThat(StatusModel.COMPLETED).isEqualTo("COMPLETED");
  }

  @Test
  void statusModel_equalsHashCodeToString() {
    StatusModel a = new StatusModel("C", "T");
    StatusModel b = new StatusModel("C", "T");
    StatusModel c = new StatusModel("C", "other");

    assertThat(a).isEqualTo(b).hasSameHashCodeAs(b).isNotEqualTo(c);
    assertThat(a.toString()).contains("code=C", "title=T");
  }

  @Test
  void runtimeProcessResponse_allArgsAndGetters() {
    StatusModel status = new StatusModel("ACTIVE", "Active");
    RuntimeProcessResponse r =
        new RuntimeProcessResponse("PI", "SPI", "PD", "key", "name", "BK", "start", "user", status);

    assertThat(r.getProcessInstanceId()).isEqualTo("PI");
    assertThat(r.getSuperProcessInstanceId()).isEqualTo("SPI");
    assertThat(r.getProcessDefinitionId()).isEqualTo("PD");
    assertThat(r.getProcessDefinitionKey()).isEqualTo("key");
    assertThat(r.getProcessDefinitionName()).isEqualTo("name");
    assertThat(r.getBusinessKey()).isEqualTo("BK");
    assertThat(r.getStartTime()).isEqualTo("start");
    assertThat(r.getStartUserId()).isEqualTo("user");
    assertThat(r.getStatus()).isSameAs(status);
  }

  @Test
  void runtimeProcessResponse_settersAndEquality() {
    RuntimeProcessResponse a = new RuntimeProcessResponse();
    assertThat(a.getProcessInstanceId()).isNull();
    assertThat(a.getStatus()).isNull();

    a.setProcessInstanceId("PI");
    a.setSuperProcessInstanceId("SPI");
    a.setProcessDefinitionId("PD");
    a.setProcessDefinitionKey("key");
    a.setProcessDefinitionName("name");
    a.setBusinessKey("BK");
    a.setStartTime("start");
    a.setStartUserId("user");
    a.setStatus(new StatusModel("C", "T"));

    RuntimeProcessResponse b =
        new RuntimeProcessResponse(
            "PI", "SPI", "PD", "key", "name", "BK", "start", "user", new StatusModel("C", "T"));

    assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
    b.setBusinessKey("other");
    assertThat(a).isNotEqualTo(b);
    assertThat(a.toString()).contains("processInstanceId=PI", "businessKey=BK");
  }

  @Test
  void historyProcessResponse_allArgsAndGetters() {
    StatusModel status = new StatusModel(StatusModel.COMPLETED, "Completed");
    HistoryProcessResponse h =
        new HistoryProcessResponse(
            "PI", "SPI", "PD", "key", "name", "BK", "start", "end", "user", "EX", status);

    assertThat(h.getProcessInstanceId()).isEqualTo("PI");
    assertThat(h.getSuperProcessInstanceId()).isEqualTo("SPI");
    assertThat(h.getProcessDefinitionId()).isEqualTo("PD");
    assertThat(h.getProcessDefinitionKey()).isEqualTo("key");
    assertThat(h.getProcessDefinitionName()).isEqualTo("name");
    assertThat(h.getBusinessKey()).isEqualTo("BK");
    assertThat(h.getStartTime()).isEqualTo("start");
    assertThat(h.getEndTime()).isEqualTo("end");
    assertThat(h.getStartUserId()).isEqualTo("user");
    assertThat(h.getExcerptId()).isEqualTo("EX");
    assertThat(h.getStatus()).isSameAs(status);
  }

  @Test
  void historyProcessResponse_settersAndEquality() {
    HistoryProcessResponse a = new HistoryProcessResponse();
    assertThat(a.getEndTime()).isNull();
    assertThat(a.getExcerptId()).isNull();

    a.setProcessInstanceId("PI");
    a.setSuperProcessInstanceId("SPI");
    a.setProcessDefinitionId("PD");
    a.setProcessDefinitionKey("key");
    a.setProcessDefinitionName("name");
    a.setBusinessKey("BK");
    a.setStartTime("start");
    a.setEndTime("end");
    a.setStartUserId("user");
    a.setExcerptId("EX");
    a.setStatus(new StatusModel("C", "T"));

    HistoryProcessResponse b =
        new HistoryProcessResponse(
            "PI",
            "SPI",
            "PD",
            "key",
            "name",
            "BK",
            "start",
            "end",
            "user",
            "EX",
            new StatusModel("C", "T"));

    assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
    b.setExcerptId("other");
    assertThat(a).isNotEqualTo(b);
    assertThat(a.toString()).contains("excerptId=EX", "endTime=end");
  }
}

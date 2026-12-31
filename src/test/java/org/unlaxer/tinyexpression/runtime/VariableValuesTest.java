package org.unlaxer.tinyexpression.runtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.unlaxer.tinyexpression.CalculationContext;
import org.unlaxer.tinyexpression.CalculationException;
import org.unlaxer.tinyexpression.parser.ExpressionTypes;

/** #305: 生成した Java が変数の値を取り出す決まり。方式をまたぐ答えは TypeDecisionsAllBackendsTest が見る。 */
public class VariableValuesTest {

  private final CalculationContext context = CalculationContext.newContext();

  @Test
  public void theKindWantedComesFirst() {
    context.set("a", 1f);
    context.set("a", "2");
    context.set("a", true);
    context.setObject("a", "object");
    assertEquals(1f, VariableValues.number(context, "a", ExpressionTypes._float, 0f));
    assertEquals("2", VariableValues.string(context, "a", ""));
    assertTrue(VariableValues.bool(context, "a", false));
    assertEquals("object", VariableValues.object(context, "a", null));
  }

  @Test
  public void onlyAValueThatWasNotPassedIsAbsent() {
    assertEquals(7, VariableValues.number(context, "a", ExpressionTypes._float, 7));
    assertEquals(7, VariableValues.numberOnly(context, "a", 7));
    assertEquals("p", VariableValues.string(context, "a", "p"));
    assertTrue(VariableValues.condition(context, "a", true));
    assertTrue(VariableValues.bool(context, "a", true));
    assertNull(VariableValues.object(context, "a", null));
  }

  @Test
  public void aStringIsReadAsTheNumberTypeOfTheFormula() {
    context.set("a", "18");
    assertEquals(18f, VariableValues.number(context, "a", ExpressionTypes._float, 0));
    assertEquals(18f, VariableValues.number(context, "a", ExpressionTypes.number, 0));
    assertEquals(18L, VariableValues.number(context, "a", ExpressionTypes._long, 0));
    assertThrows(CalculationException.class, () -> VariableValues.numberOnly(context, "a", 0));
  }

  @Test
  public void anUnusableValueNamesTheVariableButNotTheValue() {
    context.set("a", "secret");
    CalculationException failure = assertThrows(CalculationException.class,
        () -> VariableValues.number(context, "a", ExpressionTypes._float, 0));
    assertEquals("variable $a holds a string that cannot be used as a number", failure.getMessage());
    assertNull(failure.getCause());
    assertThrows(CalculationException.class, () -> VariableValues.bool(context, "a", false));
    assertFalse(VariableValues.condition(context, "a", true));
  }

  @Test
  public void anObjectIsReadByTheKindItHolds() {
    context.setObject("a", 18);
    assertEquals(18, VariableValues.number(context, "a", ExpressionTypes._float, 0f));
    assertEquals("18", VariableValues.string(context, "a", ""));
  }
}

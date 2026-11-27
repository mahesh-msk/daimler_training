package com.daimler.addressbook.ui.tests;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

/**
 * Runs all topics in order - from basic to moderate.
 * Right-click this class > Run As > SWTBot Test.
 */
@RunWith(Suite.class)
@SuiteClasses({
		Topic1_FirstStepsTest.class,
		Topic2_TreeAndTableTest.class,
		Topic3_DialogsWizardsEditorsTest.class,
		Topic4_AdvancedTest.class })
public class AllTests {
}

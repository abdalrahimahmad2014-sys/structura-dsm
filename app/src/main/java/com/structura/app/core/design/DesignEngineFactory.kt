package com.structura.app.core.design

import com.structura.app.core.model.DesignCode

object DesignEngineFactory {
    fun create(code: DesignCode): StructuralDesignEngine = when (code) {
        DesignCode.ACI_318_08 -> Aci318DesignEngine()
        DesignCode.EUROCODE_2 -> Eurocode2DesignEngine(DesignCode.EUROCODE_2)
        DesignCode.BRITISH_BS_8110 -> BritishDesignEngine(DesignCode.BRITISH_BS_8110)
        DesignCode.BRITISH_EN_1992 -> BritishDesignEngine(DesignCode.BRITISH_EN_1992)
    }
}

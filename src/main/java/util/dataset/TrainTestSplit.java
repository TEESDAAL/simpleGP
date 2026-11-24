package util.dataset;

public record TrainTestSplit<Data extends DataSet<?, ?>>(
        Data trainingSet,
        Data testSet
) {}
